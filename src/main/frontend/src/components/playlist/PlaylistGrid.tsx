import { PlaylistControllerApi, PlaylistResponseDTO } from '@/generated-skeleton-api';
import { useState } from 'react';
import ClusterSelectionModal from '../cluster/ClusterSelectionModal';
import { PlaylistCard } from './PlaylistCard';
import PlaylistDeleteDialog from './PlaylistDeleteDialog';

type TPlaylistGridProps = {
	playlists: PlaylistResponseDTO[];
	playlistControllerApi: PlaylistControllerApi;
	reloadPlaylists: () => Promise<void>;
};

export function PlaylistGrid({ playlists, playlistControllerApi, reloadPlaylists }: TPlaylistGridProps) {
	const [selectedPlaylist, setSelectedPlaylist] = useState<PlaylistResponseDTO | null>(null);
	const [showClusterModal, setShowClusterModal] = useState(false);
	const [showDeleteModal, setShowDeleteModal] = useState(false);

	const handlePlayClick = (playlist: PlaylistResponseDTO) => {
		setSelectedPlaylist(playlist);
		setShowClusterModal(true);
	};

	const handleDeleteClick = (playlist: PlaylistResponseDTO) => {
		setSelectedPlaylist(playlist);
		setShowDeleteModal(true);
	};

	const deleteAction = async () => {
		if (selectedPlaylist?.id) {
			try {
				await playlistControllerApi.deletePlaylist({ id: selectedPlaylist.id });
				setSelectedPlaylist(null);
				setShowDeleteModal(false);
				await reloadPlaylists();
			} catch (error) {
				console.error('Error deleting playlist:', error);
			}
		}
	};

	if (!playlists || playlists.length === 0) {
		return (
			<div className="flex h-full items-center justify-center">
				<p className="text-muted-foreground">No playlists available.</p>
			</div>
		);
	}

	return (
		<>
			<div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
				{playlists.map((playlist) => (
					<PlaylistCard
						key={playlist.id}
						playlist={playlist}
						onPlay={handlePlayClick}
						onDelete={handleDeleteClick}
					/>
				))}
			</div>

			{selectedPlaylist && (
				<>
					<ClusterSelectionModal
						isOpen={showClusterModal}
						onClose={() => setShowClusterModal(false)}
						playlist={selectedPlaylist}
					/>

					{/* <PlaylistEditDialog
            playlist={selectedPlaylist}
            isOpen={showEditModal}
            saveAction={saveAction}
            onClose={() => setShowEditModal(false)}
          />  */}

					<PlaylistDeleteDialog
						playlist={selectedPlaylist}
						deleteAction={deleteAction}
						isOpen={showDeleteModal}
						onClose={() => setShowDeleteModal(false)}
					/>
				</>
			)}
		</>
	);
}
