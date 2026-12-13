package com.treasure.xuper.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.treasure.xuper.R
import com.treasure.xuper.data.model.ProjectItem
import com.treasure.xuper.data.model.SessionInfo

data class ProjectSessionGroup(
    val project: ProjectItem,
    val sessions: List<SessionInfo>,
)

class ProjectSessionAdapter(
    private val onProjectLongClick: (ProjectItem) -> Unit,
    private val onNewChatClick: (ProjectItem) -> Unit,
    private val onSessionClick: (ProjectItem, SessionInfo) -> Unit,
    private val onSessionLongClick: (ProjectItem, SessionInfo) -> Unit,
) : RecyclerView.Adapter<ProjectSessionAdapter.ProjectViewHolder>() {

    private val items = mutableListOf<ProjectSessionGroup>()
    private val expandedProjectIds = mutableSetOf<String>()
    private var selectedProjectId: String? = null
    private var selectedSessionId: String? = null

    fun submitList(
        groups: List<ProjectSessionGroup>,
        selectedProjectId: String?,
        selectedSessionId: String?,
    ) {
        items.clear()
        items.addAll(groups)
        this.selectedProjectId = selectedProjectId
        this.selectedSessionId = selectedSessionId
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_project_group, parent, false)
        return ProjectViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ProjectViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvProjectName: TextView = itemView.findViewById(R.id.tvProjectName)
        private val tvProjectExpand: TextView = itemView.findViewById(R.id.tvProjectExpand)
        private val rvSessions: RecyclerView = itemView.findViewById(R.id.rvSessions)

        fun bind(group: ProjectSessionGroup) {
            val project = group.project
            val projectId = project.id.orEmpty()
            val expanded = expandedProjectIds.contains(projectId)

            tvProjectName.text = project.name.orEmpty()
            tvProjectName.setTextColor(
                itemView.context.getColor(
                    if (projectId == selectedProjectId) R.color.xuper_primary else R.color.black
                )
            )
            tvProjectExpand.text = if (expanded) "▾" else "▸"

            itemView.findViewById<View>(R.id.projectHeader).setOnClickListener {
                toggleExpanded(projectId, holder = this)
            }
            itemView.findViewById<View>(R.id.projectHeader).setOnLongClickListener {
                onProjectLongClick(project)
                true
            }

            rvSessions.visibility = if (expanded) View.VISIBLE else View.GONE
            rvSessions.layoutManager = LinearLayoutManager(itemView.context)
            rvSessions.isNestedScrollingEnabled = false
            rvSessions.adapter = SessionAdapter(
                selectedSessionId = selectedSessionId,
                onNewChatClick = { onNewChatClick(project) },
                onClick = { session -> onSessionClick(project, session) },
                onLongClick = { session -> onSessionLongClick(project, session) },
            ).also { it.submitList(group.sessions) }
        }
    }

    private fun toggleExpanded(projectId: String, holder: ProjectViewHolder) {
        if (expandedProjectIds.contains(projectId)) {
            expandedProjectIds.remove(projectId)
        } else {
            expandedProjectIds.add(projectId)
        }
        notifyItemChanged(holder.bindingAdapterPosition)
    }
}

private class SessionAdapter(
    private val selectedSessionId: String?,
    private val onNewChatClick: () -> Unit,
    private val onClick: (SessionInfo) -> Unit,
    private val onLongClick: (SessionInfo) -> Unit,
) : RecyclerView.Adapter<SessionAdapter.SessionViewHolder>() {

    private val items = mutableListOf<SessionInfo?>()

    fun submitList(sessions: List<SessionInfo>) {
        items.clear()
        items.add(null)
        items.addAll(sessions)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_session_child, parent, false)
        return SessionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class SessionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvSessionTitle: TextView = itemView.findViewById(R.id.tvSessionTitle)

        fun bind(session: SessionInfo?) {
            if (session == null) {
                tvSessionTitle.text = "＋ 新聊天"
                tvSessionTitle.setTextColor(itemView.context.getColor(R.color.xuper_primary))
                itemView.setOnClickListener { onNewChatClick() }
                itemView.setOnLongClickListener(null)
                return
            }

            tvSessionTitle.text = session.title.orEmpty()
            tvSessionTitle.setTextColor(
                itemView.context.getColor(
                    if (session.id == selectedSessionId) R.color.xuper_primary else R.color.black
                )
            )
            itemView.setOnClickListener { onClick(session) }
            itemView.setOnLongClickListener {
                onLongClick(session)
                true
            }
        }
    }
}
