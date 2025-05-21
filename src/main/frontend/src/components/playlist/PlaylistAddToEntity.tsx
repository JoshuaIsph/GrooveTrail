import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { ScrollArea } from '@/components/ui/scroll-area';
import { PlaylistControllerApi, PlaylistDTO, PlaylistDTOStateEnum } from '@/generated-skeleton-api';
import { Check, Plus } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { Label } from '../ui';

type TPlaylistGridProps = {
	selectedPlaylistId?: number;
	addPlaylistAction: (playlistId: number) => void;
	setDefaultPlaylist: (playlist: PlaylistDTO | null) => void;
	removePlaylistAction: (playlistId: number) => void;
};

export function PlaylistAddToEntity({
	addPlaylistAction,
	removePlaylistAction,
	setDefaultPlaylist,
	selectedPlaylistId,
}: TPlaylistGridProps) {
	const playlistControllerApi = useMemo(() => new PlaylistControllerApi(), []);
	const [allPlaylists, setAllPlaylists] = useState<PlaylistDTO[]>([]);
	const [isLoading, setIsLoading] = useState(true);
	const [searchTerm, setSearchTerm] = useState('');

	const reloadPlaylists = useCallback(async () => {
		setIsLoading(true);
		try {
			const res = await playlistControllerApi.getAllPlaylists();

			const filteredPlaylists = res.data.filter((p) => p.state !== PlaylistDTOStateEnum.DRAFT);

			filteredPlaylists.sort((a, b) => {
				const aScore = selectedPlaylistId === a.id ? 0 : 1;
				const bScore = selectedPlaylistId === b.id ? 0 : 1;
				return aScore - bScore;
			});

			setAllPlaylists(filteredPlaylists);
		} catch (error: any) {
			console.error('Error fetching playlists:', error);
		} finally {
			setIsLoading(false);
		}
	}, [playlistControllerApi, selectedPlaylistId]);

	useEffect(() => {
		void reloadPlaylists();
	}, [reloadPlaylists]);

	const visiblePlaylists = useMemo(() => {
		if (!searchTerm) return allPlaylists;
		const term = searchTerm.toLowerCase();
		return allPlaylists.filter(
			(s) =>
				// eslint-disable-next-line @typescript-eslint/prefer-nullish-coalescing
				s.name?.toLowerCase().includes(term) || s.description?.toLowerCase().includes(term)
		);
	}, [allPlaylists, searchTerm]);

	if (isLoading) {
		return (
			<div className="flex h-full items-center justify-center">
				<p className="text-muted-foreground">Loading Playlists...</p>
			</div>
		);
	}

	return (
		<div>
			<div className="mb-2 space-y-1">
				<Label
					htmlFor="default-playlist"
					className="text-sm font-medium"
				>
					Default Playlist
				</Label>
				<Input
					id="default-playlist"
					placeholder="Search by title or artist..."
					value={searchTerm}
					onChange={(e) => setSearchTerm(e.target.value)}
				/>
			</div>

			<ScrollArea className="max-h-[50vh] rounded-md">
				{visiblePlaylists.length > 0 ? (
					<div>
						{visiblePlaylists.map((playlist, idx) => (
							<div
								key={playlist.id}
								className={`flex items-center justify-between rounded-md border-b p-2 hover:bg-muted ${
									idx === visiblePlaylists.length - 1 ? 'border-b-0' : 'border-b-muted'
								}`}
							>
								<div className="flex items-center gap-2">
									<div>
										<div className="font-medium">{playlist.name}</div>
										<div className="flex flex-row gap-2 text-sm text-muted-foreground">
											<span>{playlist.description}</span>
										</div>
									</div>
								</div>
								<Button
									variant="ghost"
									size="icon"
									onClick={() => {
										if (!playlist.id) return;

										const isAdded = playlist.id === selectedPlaylistId;
										if (isAdded) {
											removePlaylistAction(playlist.id);
											setDefaultPlaylist(null);
										} else {
											addPlaylistAction(playlist.id);
											setDefaultPlaylist(visiblePlaylists.find((pl) => pl.id === playlist.id) ?? null);
										}
									}}
								>
									{playlist.id === selectedPlaylistId ? (
										<Check className="h-4 w-4 text-primary" />
									) : (
										<Plus className="h-4 w-4" />
									)}
								</Button>
							</div>
						))}
					</div>
				) : (
					<div className="flex h-full items-center justify-center text-muted-foreground">No playlists found</div>
				)}
			</ScrollArea>
		</div>
	);
}
