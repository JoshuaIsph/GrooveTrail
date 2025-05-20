import { PlaylistControllerApi, PlaylistDTO } from '@/generated-skeleton-api';
import { useState } from 'react';
import ClusterSelectionModal from '../cluster/ClusterSelectionModal';
import { PlaylistCard } from './PlaylistCard';
import { PlaylistCreateDialog } from './PlaylistCreateDialog';
import PlaylistDeleteDialog from './PlaylistDeleteDialog';
import { PlaylistEditSongsDialog } from './PlaylistEditSongsDialog';

type TPlaylistGridProps = {
	playlists: PlaylistDTO[];
	playlistControllerApi: PlaylistControllerApi;
	reloadPlaylists: () => Promise<void>;
};

export function PlaylistGrid({ playlists, playlistControllerApi, reloadPlaylists }: TPlaylistGridProps) {
	const [selectedPlaylist, setSelectedPlaylist] = useState<PlaylistDTO | null>(null);
	const [showClusterModal, setShowClusterModal] = useState(false);
	const [showEditModal, setShowEditModal] = useState(false);
	const [showEditSongsModal, setShowEditSongsModal] = useState(false);
	const [showDeleteModal, setShowDeleteModal] = useState(false);

	const handlePlayClick = (playlist: PlaylistDTO) => {
		setSelectedPlaylist(playlist);
		setShowClusterModal(true);
	};

	const handleEditClick = (playlist: PlaylistDTO) => {
		setSelectedPlaylist(playlist);
		setShowEditModal(true);
	};

	const handleEditSongsClick = (playlist: PlaylistDTO) => {
		setSelectedPlaylist(playlist);
		setShowEditSongsModal(true);
	};

	const handleDeleteClick = (playlist: PlaylistDTO) => {
		setSelectedPlaylist(playlist);
		setShowDeleteModal(true);
	};

	const handleClose = () => {
		setSelectedPlaylist(null);
		setShowClusterModal(false);
		setShowEditModal(false);
		setShowDeleteModal(false);
	};

	const editAction = async (playlist: PlaylistDTO) => {
		if (!playlist.id) return;

		console.log('Editing playlist:', playlist);

		try {
			await playlistControllerApi.updatePlaylist({ id: playlist.id, playlistDTO: playlist });
			setSelectedPlaylist(null);
			setShowEditModal(false);
			await reloadPlaylists();
		} catch (error) {
			console.error('Error saving playlist:', error);
		}
	};

	const deleteAction = async () => {
		if (!selectedPlaylist?.id) return;

		try {
			await playlistControllerApi.deletePlaylist({ id: selectedPlaylist.id });
			setSelectedPlaylist(null);
			setShowDeleteModal(false);
			await reloadPlaylists();
		} catch (error) {
			console.error('Error deleting playlist:', error);
		}
	};

	const addSongAction = async (playlistId: number, songId: number) => {
		if (!playlistId || !songId) return;

		try {
			const updatedPlaylist = await playlistControllerApi.addExistingSongToPlaylist({ id: playlistId, songId });
			setSelectedPlaylist(updatedPlaylist.data);
		} catch (error) {
			console.error('Error adding song to playlist:', error);
		}
	};

	const removeSongAction = async (playlistId: number, songId: number) => {
		if (!playlistId || !songId) return;

		try {
			const updatedPlaylist = await playlistControllerApi.removeSongFromPlaylist({ id: playlistId, songId });
			setSelectedPlaylist(updatedPlaylist.data);
		} catch (error) {
			console.error('Error removing song from playlist:', error);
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
						onEdit={handleEditClick}
						onEditSongs={handleEditSongsClick}
						onDelete={handleDeleteClick}
					/>
				))}
			</div>

			{selectedPlaylist && (
				<>
					<ClusterSelectionModal
						isOpen={showClusterModal}
						onClose={handleClose}
						playlist={selectedPlaylist}
					/>

					<PlaylistCreateDialog
						playlist={selectedPlaylist}
						isOpen={showEditModal}
						editAction={editAction}
						onClose={handleClose}
					/>

					<PlaylistEditSongsDialog
						isOpen={showEditSongsModal}
						playlist={selectedPlaylist}
						addSongAction={addSongAction}
						removeSongAction={removeSongAction}
						onClose={handleClose}
					/>

					<PlaylistDeleteDialog
						playlist={selectedPlaylist}
						deleteAction={deleteAction}
						isOpen={showDeleteModal}
						onClose={handleClose}
					/>
				</>
			)}
		</>
	);
}
