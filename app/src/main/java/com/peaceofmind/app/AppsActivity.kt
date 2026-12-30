package com.peaceofmind.app

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.Switch
import android.widget.TextView

/** Apps: every app on the phone with its "Allow during PoM" switch. */
class AppsActivity : LockedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.apps)
    }

    override fun onUnlockedResume() {
        findViewById<ListView>(R.id.list).adapter = Adapter(groupedRows())
    }

    private class Header(val title: String, val apps: List<App>)

    /** A heading (Header) followed by its apps (App), "Other" last. */
    private fun groupedRows(): List<Any> {
        val exempt = exemptPackages(this)
        val category = categorizer(this)
        val other = getString(R.string.cat_other)
        return installedApps(this)
            .filter { it.pkg !in exempt }
            .groupBy { category(it.pkg) }
            .entries
            .sortedWith(compareBy({ it.key == other }, { it.key }))
            .flatMap { listOf(Header(it.key, it.value)) + it.value }
    }

    private inner class Adapter(private val rows: List<Any>) : BaseAdapter() {
        override fun getCount() = rows.size
        override fun getItem(position: Int) = rows[position]
        override fun getViewTypeCount() = 2
        override fun getItemViewType(position: Int) = if (rows[position] is App) 0 else 1
        override fun areAllItemsEnabled() = false
        override fun isEnabled(position: Int) = rows[position] is App
        override fun getItemId(position: Int) = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val app = rows[position] as? App
                ?: return header(rows[position] as Header, convertView, parent)
            val row = convertView ?: layoutInflater.inflate(R.layout.app_row, parent, false)
            row.findViewById<ImageView>(R.id.icon).setImageDrawable(app.icon)
            row.findViewById<TextView>(R.id.name).text = app.label
            row.findViewById<Switch>(R.id.allow).apply {
                setOnCheckedChangeListener(null) // rows are reused
                isChecked = app.pkg !in Store(context).blocked
                contentDescription = getString(R.string.allow_app, app.label)
                setOnCheckedChangeListener { _, checked ->
                    allow(listOf(app), checked)
                }
            }
            return row
        }

        /** The category's switch is on only when all its apps are allowed. */
        private fun header(header: Header, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: layoutInflater.inflate(R.layout.app_header, parent, false)
            view.findViewById<TextView>(R.id.title).text = header.title
            view.findViewById<Switch>(R.id.all).apply {
                setOnCheckedChangeListener(null) // rows are reused
                isChecked = header.apps.none { it.pkg in Store(context).blocked }
                contentDescription = getString(R.string.allow_app, header.title)
                setOnCheckedChangeListener { _, checked -> allow(header.apps, checked) }
            }
            return view
        }

        private fun allow(apps: List<App>, allowed: Boolean) {
            apps.forEach { Store(this@AppsActivity).setAllowed(it.pkg, allowed) }
            PauseService.sync()
            notifyDataSetChanged() // keeps the category and app switches in step
        }
    }
}
