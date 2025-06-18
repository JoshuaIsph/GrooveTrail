import { PlaylistControllerApi, PlaylistDTO } from '@/generated-skeleton-api';
import { registerRefetchHandler } from '@/utilities';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';
import { PlaylistGrid } from './PlaylistGrid';

export function PlaylistPage() {
	const playlistControllerApi = useMemo(() => new PlaylistControllerApi(), []);

	const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);
	const [loading, setLoading] = useState(true);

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
		} catch (error: any) {
			console.error('Error fetching playlists:', error);
			toast.error('Error fetching playlists');
		} finally {
			setLoading(false);
		}
	}, [playlistControllerApi]);

	useEffect(() => {
		void reloadPlaylists();
	}, [reloadPlaylists]);

	useEffect(() => {
		const unregisterPlaylist = registerRefetchHandler('PLAYLIST', (_id, action) => {
			console.debug('[SSE] PLAYLIST event received, action:', action);
			void reloadPlaylists();
		});

		return unregisterPlaylist;
	}, [reloadPlaylists]);

	if (loading) {
		return (
			<div className="flex h-full items-center justify-center">
				<p className="text-muted-foreground">Loading Playlists...</p>
			</div>
		);
	}

	return (
		<>
			<PlaylistGrid
				playlists={playlists}
				playlistControllerApi={playlistControllerApi}
				setPlaylists={setPlaylists}
			/>
		</>
	);
}
