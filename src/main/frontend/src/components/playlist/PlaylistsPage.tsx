import { FavoritePlaylistControllerApi, PlaylistControllerApi, PlaylistDTO } from '@/generated-skeleton-api';
import { registerRefetchHandler } from '@/utilities';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';
import { PlaylistGrid } from './PlaylistGrid';

export type TPlaylistWithFavorite = PlaylistDTO & {
	isFavorite: boolean;
};

export function PlaylistPage() {
	const playlistControllerApi = useMemo(() => new PlaylistControllerApi(), []);
	const favoriteControllerApi = useMemo(() => new FavoritePlaylistControllerApi(), []);

	const [playlists, setPlaylists] = useState<TPlaylistWithFavorite[]>([]);
	const [loading, setLoading] = useState(true);

	const reloadPlaylists = useCallback(async () => {
		setLoading(true);
		try {
			const [allPlaylistsRes, favoritesRes] = await Promise.all([
				playlistControllerApi.getAllPlaylists(),
				new FavoritePlaylistControllerApi().getFavorites(),
			]);

			const favoriteArray = [...favoritesRes.data];
			const favoriteIds = new Set(favoriteArray.map((fav) => fav.id));
			const mergedPlaylists: TPlaylistWithFavorite[] = allPlaylistsRes.data.map((pl: PlaylistDTO) => ({
				...pl,
				isFavorite: favoriteIds.has(pl.id),
			}));

			mergedPlaylists.sort((a, b) => {
				const aScore = (a.isOwnedByUser ? 0 : 1) + (a.state === 'DRAFT' ? 0 : 1);
				const bScore = (b.isOwnedByUser ? 0 : 1) + (b.state === 'DRAFT' ? 0 : 1);
				return aScore - bScore;
			});

			setPlaylists(mergedPlaylists);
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
				favoriteControllerApi={favoriteControllerApi}
			/>
		</>
	);
}
