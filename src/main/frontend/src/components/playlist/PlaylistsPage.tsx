import { PlaylistControllerApi, PlaylistCreateDTO, PlaylistDTO } from '@/generated-skeleton-api';
import { Music } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { Button } from '../ui';
import { PlaylistCreateDialog } from './PlaylistCreateDialog';
import { PlaylistGrid } from './PlaylistGrid';

export function PlaylistPage() {
	const playlistControllerApi = useMemo(() => new PlaylistControllerApi(), []);

	const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);
	const [loading, setLoading] = useState(true);
	const [showCreateModal, setShowCreateModal] = useState(false);

	const reloadPlaylists = useCallback(async () => {
		setLoading(true);
		try {
			const res = await playlistControllerApi.getAllPlaylists();

			// sort playlists to first show the ones with isOwnedByUser
			// and sort to first show draft playlists
			res.data.sort((a, b) => {
				const aScore = (a.isOwnedByUser ? 0 : 1) + (a.state === 'DRAFT' ? 0 : 1);
				const bScore = (b.isOwnedByUser ? 0 : 1) + (b.state === 'DRAFT' ? 0 : 1);
				return aScore - bScore;
			});

			setPlaylists(res.data);
			console.log('Playlists:', res);
		} catch (error: any) {
			console.error('Error fetching playlists:', error);
		} finally {
			setLoading(false);
		}
	}, [playlistControllerApi]);

	useEffect(() => {
		void reloadPlaylists();
	}, [reloadPlaylists]);

	const createAction = async (newPlaylist: PlaylistCreateDTO) => {
		try {
			await playlistControllerApi.createPlaylist({ playlistCreateDTO: newPlaylist });
			setShowCreateModal(false);
			await reloadPlaylists();
		} catch (error) {
			console.error('Error saving playlist:', error);
		}
	};

	if (loading) {
		return (
			<div className="flex h-full items-center justify-center">
				<p className="text-muted-foreground">Loading Playlists...</p>
			</div>
		);
	}

	return (
		<>
			<div className="mb-4 flex items-center justify-between">
				<h2 className="text-2xl font-semibold">Playlist Overview</h2>
				<Button onClick={() => setShowCreateModal(true)}>
					<Music className="mr-2 h-4 w-4" />
					Create New Playlist
				</Button>
			</div>

			<PlaylistCreateDialog
				isOpen={showCreateModal}
				onClose={() => setShowCreateModal(false)}
				createAction={createAction}
			/>

			<PlaylistGrid
				playlists={playlists}
				playlistControllerApi={playlistControllerApi}
				reloadPlaylists={reloadPlaylists}
			/>
		</>
	);
}
