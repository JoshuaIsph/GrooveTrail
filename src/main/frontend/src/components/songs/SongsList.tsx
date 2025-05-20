import { PlaylistDTO, SongControllerApi, SongDTO } from '@/generated-skeleton-api';
import { Check, Plus } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { Button, ScrollArea } from '../ui';

type TPlaylistGridProps = {
	playlist: PlaylistDTO;
	addSongAction: (playlistId: number, songId: number) => Promise<void>;
	removeSongAction: (playlistId: number, songId: number) => Promise<void>;
};

export function SongsList({ playlist, addSongAction, removeSongAction }: TPlaylistGridProps) {
	const songControllerApi = useMemo(() => new SongControllerApi(), []);

	const [allSongs, setAllSongs] = useState<SongDTO[]>([]);
	const [addedSongs, setAddedSongs] = useState<SongDTO[]>(playlist.songs ?? []);
	const [isLoading, setIsLoading] = useState(true);

	const reloadSongs = useCallback(async () => {
		setIsLoading(true);
		try {
			const res = await songControllerApi.getAllSongs();

			// sort songs to first show already added
			res.data.sort((a, b) => {
				const aScore = addedSongs.some((s) => s.id === a.id) ? 0 : 1;
				const bScore = addedSongs.some((s) => s.id === b.id) ? 0 : 1;
				return aScore - bScore;
			});

			setAllSongs(res.data);
			console.log('Songs:', res);
		} catch (error: any) {
			console.error('Error fetching songs:', error);
		} finally {
			setIsLoading(false);
		}
	}, [songControllerApi, addedSongs]);

	useEffect(() => {
		void reloadSongs();
	}, [reloadSongs]);

	useEffect(() => {
		setAddedSongs(playlist.songs ?? []);
	}, [playlist]);

	if (isLoading) {
		return (
			<div className="flex h-full items-center justify-center">
				<p className="text-muted-foreground">Loading Songs...</p>
			</div>
		);
	}

	return (
		<ScrollArea className="min-h-[200px] rounded-md border p-2">
			{allSongs.length > 0 ? (
				<div className="space-y-2">
					{allSongs.map((song) => (
						<div
							key={song.id}
							className="flex items-center justify-between rounded-md p-2 hover:bg-muted"
						>
							<div className="flex items-center gap-2">
								<div>
									<div className="font-medium">{song.title}</div>
									<div className="flex flex-row gap-2 text-sm text-muted-foreground">
										<span>{song.artist}</span>
										<span>|</span>
										<span>{song.duration}</span>
									</div>
								</div>
							</div>
							<Button
								variant="ghost"
								size="icon"
								onClick={() => {
									if (!song.id || !playlist.id) return;

									const isAdded = addedSongs.some((s) => s.id === song.id);

									const action = isAdded ? removeSongAction(playlist.id, song.id) : addSongAction(playlist.id, song.id);

									void action.catch((err) => console.error('Error updating song:', err));
								}}
							>
								{addedSongs.some((s) => s.id === song.id) ? (
									<Check className="h-4 w-4 text-primary" />
								) : (
									<Plus className="h-4 w-4" />
								)}
							</Button>
						</div>
					))}
				</div>
			) : (
				<div className="flex h-full items-center justify-center text-muted-foreground">No songs found</div>
			)}
		</ScrollArea>
	);
}
