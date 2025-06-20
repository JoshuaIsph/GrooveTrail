import {
	PlaylistCreateDTO,
	PlaylistCreateDTOStateEnum,
	PlaylistDTO,
	PlaylistDTOStateEnum,
	SongDTO,
} from '@/generated-skeleton-api';
import { stateColorMap } from '@/lib';
import { Check, X } from 'lucide-react';
import { useEffect, useState } from 'react';
import { toast } from 'sonner';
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

type TPlaylistProps = {
	isOpen: boolean;
	onClose: () => void;
	playlist?: PlaylistDTO;
	createAction?: (data: PlaylistCreateDTO, songIds: number[]) => Promise<void>;
	editAction?: (playlist: PlaylistDTO) => Promise<void>;
	isLoading?: boolean;
};

export function PlaylistDialog({
	isOpen,
	onClose,
	playlist,
	createAction,
	editAction,
	isLoading = false,
}: TPlaylistProps) {
	const isEditMode = !!playlist;

	const [name, setName] = useState(playlist?.name ?? '');
	const [description, setDescription] = useState(playlist?.description ?? '');
	const [state, setState] = useState<PlaylistDTOStateEnum | PlaylistCreateDTOStateEnum>(
		playlist?.state ?? PlaylistCreateDTOStateEnum.DRAFT
	);
	const [selectedSongs, setSelectedSongs] = useState<SongDTO[]>(playlist?.songs ?? []);

	useEffect(() => {
		if (playlist) {
			setName(playlist.name ?? '');
			setDescription(playlist.description ?? '');
			setState(playlist.state ?? PlaylistCreateDTOStateEnum.DRAFT);
			setSelectedSongs(playlist.songs ?? []);
		}
	}, [playlist]);

	const isFormValid = name.trim() !== '' && description.trim() !== '';

	const handleSubmit = async () => {
		if (!isFormValid) return;

		try {
			if (isEditMode && playlist?.id && editAction) {
				// @ts-expect-error - isFavorite is passed in
				const { isFavorite, ...playlistData } = playlist;
				await editAction({
					...playlistData,
					name,
					description,
					state,
					songs: selectedSongs,
				});
				toast.success('Playlist updated');
			} else if (createAction) {
				await createAction(
					{ name, description, state: state as PlaylistCreateDTOStateEnum },
					selectedSongs.map((s) => s.id!)
				);
				toast.success('Playlist created');
			}
			onClose();
		} catch (e) {
			console.error('Error saving playlist:', e);
			toast.error('Failed to save playlist');
		}
	};

	return (
		<Dialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<DialogContent className="max-w-3xl">
				<DialogHeader>
					<DialogTitle>{isEditMode ? 'Edit' : 'Create'} Playlist</DialogTitle>
				</DialogHeader>

				<div className="flex flex-col gap-4">
					<div className="flex flex-row items-center gap-4">
						<div className="w-full space-y-1">
							<Label>Playlist Name</Label>
							<Input
								value={name}
								onChange={(e) => setName(e.target.value)}
							/>
						</div>

						<div className="space-y-1">
							<Label>State</Label>
							<Select
								value={state}
								onValueChange={(v) => setState(v as PlaylistDTOStateEnum)}
							>
								<SelectTrigger className="min-w-[120px]">
									<SelectValue placeholder="State" />
								</SelectTrigger>
								<SelectContent>
									{Object.values(PlaylistDTOStateEnum).map((s) => (
										<SelectItem
											key={s}
											value={s}
										>
											<div className="flex items-center gap-2">
												<span className={`h-3 w-3 rounded-sm ${stateColorMap[s]}`} />
												{s.charAt(0) + s.slice(1).toLowerCase()}
											</div>
										</SelectItem>
									))}
								</SelectContent>
							</Select>
						</div>
					</div>

					<div className="space-y-1">
						<Label>Description</Label>
						<Textarea
							rows={3}
							value={description}
							onChange={(e) => setDescription(e.target.value)}
						/>
					</div>

					<div className="space-y-1">
						<Label>Songs</Label>
						<SongsList
							selectedSongs={selectedSongs}
							setSelectedSongs={setSelectedSongs}
						/>
					</div>
				</div>

				<DialogFooter>
					<Button
						variant="outline"
						onClick={onClose}
					>
						<X />
						Cancel
					</Button>
					<Button
						onClick={() => void handleSubmit()}
						disabled={!isFormValid || isLoading}
					>
						<Check />
						{isLoading ? 'Saving...' : 'Save'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
