import {
	PlaylistCreateDTO,
	PlaylistCreateDTOStateEnum,
	PlaylistDTO,
	PlaylistDTOStateEnum,
} from '@/generated-skeleton-api';
import { stateColorMap } from '@/lib';
import { Save } from 'lucide-react';
import { useState } from 'react';
import { SongsList } from '../songs';
import {
	Button,
	Dialog,
	DialogContent,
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
	addSongAction?: (playlistId: number, songId: number) => Promise<void>;
	removeSongAction?: (playlistId: number, songId: number) => Promise<void>;
};

export function PlaylistCreateDialog({
	isOpen,
	onClose,
	playlist,
	createAction,
	editAction,
	addSongAction,
	removeSongAction,
}: TPlaylistEditProps) {
	const [isEditMode] = useState(!!playlist);

	const [name, setName] = useState(playlist?.name ?? '');
	const [description, setDescription] = useState(playlist?.description ?? '');
	const [state, setState] = useState<PlaylistCreateDTOStateEnum>(playlist?.state ?? PlaylistCreateDTOStateEnum.DRAFT);

	return (
		<Dialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<DialogContent className={isEditMode ? 'min-h-[60vh]' : ''}>
				<DialogHeader>
					<DialogTitle>{isEditMode ? 'Edit' : 'Create'} a Playlist</DialogTitle>
				</DialogHeader>

				<div className="flex flex-col gap-4">
					<div className="flex flex-row items-center gap-4">
						<div className="w-full space-y-1">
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

						{isEditMode && (
							<div className="space-y-1">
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
									<SelectTrigger className="min-w-[115px]">
										<SelectValue placeholder="Select state" />
									</SelectTrigger>
									<SelectContent>
										{Object.values(PlaylistDTOStateEnum).map((s) => (
											<SelectItem
												key={s}
												value={s}
											>
												<div className="flex flex-row items-center gap-2">
													<span className={`h-3 w-3 rounded-sm ${stateColorMap[s]}`} />
													{s.charAt(0).toUpperCase() + s.slice(1).toLowerCase()}
												</div>
											</SelectItem>
										))}
									</SelectContent>
								</Select>
							</div>
						)}
					</div>

					<div className="space-y-1">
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
						<>
							{playlist && addSongAction && removeSongAction && (
								<div className="space-y-1">
									<Label
										htmlFor="edit-playlist-state"
										className="text-sm font-medium"
									>
										Songs
									</Label>
									<SongsList
										playlist={playlist}
										addSongAction={addSongAction}
										removeSongAction={removeSongAction}
									/>
								</div>
							)}
						</>
					)}
				</div>

				<DialogFooter>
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
