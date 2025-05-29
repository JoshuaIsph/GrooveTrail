import { PlaylistDTO } from '@/generated-skeleton-api';
import { Check } from 'lucide-react';
import { SongsList } from '../songs';
import { Button, Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from '../ui';

type TEditSongsProps = {
	isOpen: boolean;
	onClose: () => void;
	playlist: PlaylistDTO;
	addSongAction: (playlistId: number, songId: number) => Promise<void>;
	removeSongAction: (playlistId: number, songId: number) => Promise<void>;
};

export function PlaylistEditSongsDialog({
	isOpen,
	onClose,
	playlist,
	addSongAction,
	removeSongAction,
}: TEditSongsProps) {
	return (
		<Dialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<DialogContent>
				<DialogHeader className="flex-1">
					<DialogTitle>Edit Songs of a Playlist</DialogTitle>
				</DialogHeader>

				{playlist && addSongAction && removeSongAction && (
					<SongsList
						playlist={playlist}
						addSongAction={addSongAction}
						removeSongAction={removeSongAction}
					/>
				)}

				<DialogFooter className="flex-1">
					<Button onClick={onClose}>
						<Check />
						Done
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
