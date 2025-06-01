import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { ScrollArea } from '@/components/ui/scroll-area';
import { PlaylistDTO, SongControllerApi, SongDTO } from '@/generated-skeleton-api';
import { Check, Plus } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';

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
	const [searchTerm, setSearchTerm] = useState('');

	const reloadSongs = useCallback(async () => {
		setIsLoading(true);
		try {
			const res = await songControllerApi.getAllSongs();

			res.data.sort((a, b) => {
				const aScore = addedSongs.some((s) => s.id === a.id) ? 0 : 1;
				const bScore = addedSongs.some((s) => s.id === b.id) ? 0 : 1;
				return aScore - bScore;
			});

			setAllSongs(res.data);
		} catch (error: any) {
			console.error('Error fetching songs:', error);
			toast.error('Error fetching songs');
		} finally {
			setIsLoading(false);
		}
	}, [songControllerApi, addedSongs]);

	useEffect(() => {
		void reloadSongs();
	}, [reloadSongs]);

	useEffect(() => {
		setAddedSongs(playlist.songs ?? []);
	}, [playlist.songs]);

	const visibleSongs = useMemo(() => {
		if (!searchTerm) return allSongs;
		const term = searchTerm.toLowerCase();
		return allSongs.filter(
			(s) =>
				// eslint-disable-next-line @typescript-eslint/prefer-nullish-coalescing
				s.title?.toLowerCase().includes(term) || s.artist?.toLowerCase().includes(term)
		);
	}, [allSongs, searchTerm]);

	if (isLoading) {
		return (
			<div className="flex h-full items-center justify-center">
				<p className="text-muted-foreground">Loading Songs...</p>
			</div>
		);
	}

	return (
		<div>
			<div className="mb-2">
				<Input
					placeholder="Search by title or artist..."
					value={searchTerm}
					onChange={(e) => setSearchTerm(e.target.value)}
				/>
			</div>

			<ScrollArea className="max-h-[50vh] rounded-md">
				{visibleSongs.length > 0 ? (
					<div>
						{visibleSongs.map((song, idx) => (
							<div
								key={song.id}
								className={`flex items-center justify-between rounded-md border-b p-2 hover:bg-muted ${
									idx === visibleSongs.length - 1 ? 'border-b-0' : 'border-b-muted'
								}`}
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
										const action = isAdded
											? removeSongAction(playlist.id, song.id)
											: addSongAction(playlist.id, song.id);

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
		</div>
	);
}
