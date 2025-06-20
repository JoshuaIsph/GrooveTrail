import { SongControllerApi, SongDTO } from '@/generated-skeleton-api';
import { Check, Plus } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';
import { Button, Input, ScrollArea } from '../ui';

type TSongsListProps = {
	selectedSongs: SongDTO[];
	setSelectedSongs: (songs: SongDTO[]) => void;
};

export function SongsList({ selectedSongs, setSelectedSongs }: TSongsListProps) {
	const songControllerApi = useMemo(() => new SongControllerApi(), []);
	const [allSongs, setAllSongs] = useState<SongDTO[]>([]);
	const [searchTerm, setSearchTerm] = useState('');
	const [isLoading, setIsLoading] = useState(true);

	const reloadSongs = useCallback(async () => {
		setIsLoading(true);
		try {
			const res = await songControllerApi.getAllSongs();
			setAllSongs(res.data);
		} catch (error) {
			console.error('Error fetching songs:', error);
			toast.error('Error fetching songs');
		} finally {
			setIsLoading(false);
		}
	}, [songControllerApi]);

	useEffect(() => {
		void reloadSongs();
	}, [reloadSongs]);

	const sortedVisibleSongs = useMemo(() => {
		const sorted = [...allSongs].sort((a, b) => {
			const aScore = selectedSongs.some((s) => s.id === a.id) ? 0 : 1;
			const bScore = selectedSongs.some((s) => s.id === b.id) ? 0 : 1;
			return aScore - bScore;
		});

		if (!searchTerm) return sorted;

		const term = searchTerm.toLowerCase();
		return sorted.filter((s) => s.title?.toLowerCase().includes(term) ?? s.artist?.toLowerCase().includes(term));
	}, [allSongs, selectedSongs, searchTerm]);

	const toggleSong = (song: SongDTO) => {
		const exists = selectedSongs.some((s) => s.id === song.id);
		if (exists) {
			setSelectedSongs(selectedSongs.filter((s) => s.id !== song.id));
		} else {
			setSelectedSongs([...selectedSongs, song]);
		}
	};

	const visibleSongs = useMemo(() => {
		if (!searchTerm) return allSongs;
		const term = searchTerm.toLowerCase();
		return allSongs.filter((s) => s.title?.toLowerCase().includes(term) ?? s.artist?.toLowerCase().includes(term));
	}, [allSongs, searchTerm]);

	if (isLoading) {
		return <div className="flex h-full items-center justify-center">Loading Songs...</div>;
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
				{sortedVisibleSongs.length > 0 ? (
					<div>
						{visibleSongs.map((song, idx) => {
							const isAdded = selectedSongs.some((s) => s.id === song.id);
							return (
								<div
									key={song.id}
									className={`flex items-center justify-between rounded-md border-b p-2 hover:bg-muted ${
										idx === visibleSongs.length - 1 ? 'border-b-0' : 'border-b-muted'
									}`}
								>
									<div className="flex flex-col">
										<span className="font-medium">{song.title}</span>
										<span className="text-sm text-muted-foreground">
											{song.artist} | {song.duration}
										</span>
									</div>
									<Button
										variant="ghost"
										size="icon"
										onClick={() => toggleSong(song)}
									>
										{isAdded ? <Check className="h-4 w-4 text-primary" /> : <Plus className="h-4 w-4" />}
									</Button>
								</div>
							);
						})}
					</div>
				) : (
					<div className="py-4 text-center text-muted-foreground">No songs found</div>
				)}
			</ScrollArea>
		</div>
	);
}
