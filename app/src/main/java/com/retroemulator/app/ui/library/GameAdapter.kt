package com.retroemulator.app.ui.library

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.retroemulator.app.R
import com.retroemulator.app.data.local.Game
import com.retroemulator.app.databinding.ItemGameBinding

/**
 * Adapter para lista de jogos na biblioteca
 */
class GameAdapter(
    private val onGameClick: (Game) -> Unit,
    private val onGameLongClick: (Game) -> Unit
) : ListAdapter<Game, GameAdapter.GameViewHolder>(GameDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GameViewHolder {
        val binding = ItemGameBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return GameViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GameViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GameViewHolder(
        private val binding: ItemGameBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onGameClick(getItem(position))
                }
            }

            binding.root.setOnLongClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onGameLongClick(getItem(position))
                }
                true
            }
        }

        fun bind(game: Game) {
            binding.apply {
                textGameTitle.text = game.title
                textConsole.text = game.console.displayName
                textPlayTime.text = game.getFormattedPlayTime()

                // Ícone do console
                val consoleIcon = when (game.console) {
                    com.retroemulator.app.data.local.ConsoleType.SNES -> R.drawable.ic_snes
                    com.retroemulator.app.data.local.ConsoleType.GBA -> R.drawable.ic_gba
                }
                imageConsole.setImageResource(consoleIcon)

                // Badge de favorito
                imageFavorite.visibility = if (game.isFavorite) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.GONE
                }

                // Badge de instalado
                chipInstalled.visibility = if (game.isInstalled) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.GONE
                }

                // Última sessão
                textLastPlayed.visibility = if (game.lastPlayed != null) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.GONE
                }
            }
        }
    }

    class GameDiffCallback : DiffUtil.ItemCallback<Game>() {
        override fun areItemsTheSame(oldItem: Game, newItem: Game): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Game, newItem: Game): Boolean {
            return oldItem == newItem
        }
    }
}
