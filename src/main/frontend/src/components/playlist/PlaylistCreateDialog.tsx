import { PlaylistCreateDTO, PlaylistCreateDTOStateEnum } from '@/generated-skeleton-api';
import { Save } from 'lucide-react';
import { useState } from 'react';
import {
	Button,
	Dialog,
	DialogContent,
	DialogDescription,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	Input,
	Label,
	Textarea,
} from '../ui';

type TPlaylistEditProps = {
	isOpen: boolean;
	createAction: (newPlaylist: PlaylistCreateDTO) => Promise<void>;
	onClose: () => void;
};

export function PlaylistCreateDialog({ isOpen, createAction, onClose }: TPlaylistEditProps) {
	const [name, setName] = useState('');
	const [description, setDescription] = useState('');
	const state = PlaylistCreateDTOStateEnum.DRAFT;

	return (
		<Dialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<DialogContent className="sm:max-w-md">
				<DialogHeader className="mb-6">
					<DialogTitle className="text-2xl">Create a Playlist</DialogTitle>
					<DialogDescription>
						Add the general information about the Playlist. It will be created as a Draft and you will then be able to
						add songs later.
					</DialogDescription>
				</DialogHeader>

				<div className="space-y-6">
					<div className="space-y-2">
						<Label
							htmlFor="playlist-name"
							className="text-sm font-medium"
						>
							Playlist Name
						</Label>
						<Input
							id="playlist-name"
							value={name}
							onChange={(e) => setName(e.target.value)}
						/>
					</div>

					<div className="space-y-2">
						<Label
							htmlFor="playlist-description"
							className="text-sm font-medium"
						>
							Description
						</Label>
						<Textarea
							id="playlist-description"
							value={description}
							onChange={(e) => setDescription(e.target.value)}
							rows={3}
						/>
					</div>
				</div>

				<DialogFooter className="mt-6">
					<Button
						variant="outline"
						onClick={onClose}
					>
						Cancel
					</Button>
					<Button
						onClick={() => {
							void createAction({ name, description, state });
						}}
					>
						<Save className="mr-2 h-4 w-4" />
						Save Playlist
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
