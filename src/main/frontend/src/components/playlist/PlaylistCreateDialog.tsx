import {
	PlaylistCreateDTO,
	PlaylistCreateDTOStateEnum,
	PlaylistDTO,
	PlaylistDTOStateEnum,
} from '@/generated-skeleton-api';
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
	Select,
	SelectContent,
	SelectItem,
	SelectTrigger,
	SelectValue,
	Textarea,
} from '../ui';

type TPlaylistEditProps = {
	isOpen: boolean;
	onClose: () => void;
	playlist?: PlaylistDTO;
	createAction?: (newPlaylist: PlaylistCreateDTO) => Promise<void>;
	editAction?: (playlist: PlaylistDTO) => Promise<void>;
};

export function PlaylistCreateDialog({ isOpen, onClose, playlist, createAction, editAction }: TPlaylistEditProps) {
	const [isEditMode] = useState(!!playlist);

	const [name, setName] = useState(playlist?.name ?? '');
	const [description, setDescription] = useState(playlist?.description ?? '');
	const [state, setState] = useState<PlaylistCreateDTOStateEnum>(playlist?.state ?? PlaylistCreateDTOStateEnum.DRAFT);

	return (
		<Dialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<DialogContent className="sm:max-w-md">
				<DialogHeader className="mb-6">
					<DialogTitle className="text-2xl">{isEditMode ? 'Edit' : 'Create'} a Playlist</DialogTitle>
					<DialogDescription>
						{isEditMode
							? 'Update the name, description, and state of your playlist.'
							: 'Add the general information about the Playlist. It will be created as a Draft and you will then be able to add songs later.'}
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

					{isEditMode && (
						<div className="space-y-2">
							<Label
								htmlFor="edit-playlist-state"
								className="text-sm font-medium"
							>
								State
							</Label>
							<Select
								value={state}
								onValueChange={(value) => setState(value as PlaylistDTOStateEnum)}
							>
								<SelectTrigger>
									<SelectValue placeholder="Select state" />
								</SelectTrigger>
								<SelectContent>
									{Object.values(PlaylistDTOStateEnum).map((s) => (
										<SelectItem
											key={s}
											value={s}
										>
											{s.charAt(0).toUpperCase() + s.slice(1).toLowerCase()}
										</SelectItem>
									))}
								</SelectContent>
							</Select>
						</div>
					)}
				</div>

				<DialogFooter className="mt-6">
					<Button
						variant="outline"
						onClick={onClose}
					>
						Cancel
					</Button>

					{createAction && (
						<Button
							onClick={() => {
								void createAction({ name, description, state });
							}}
						>
							<Save className="mr-2 h-4 w-4" />
							Save Playlist
						</Button>
					)}
					{editAction && (
						<Button
							onClick={() => {
								void editAction({
									...playlist,
									name,
									description,
									state,
								} as PlaylistDTO);
							}}
						>
							<Save className="mr-2 h-4 w-4" />
							Save Changes
						</Button>
					)}
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
