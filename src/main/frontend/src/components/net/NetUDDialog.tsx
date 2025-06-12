import { NetCreateDTO, NetDTO } from '@/generated-skeleton-api';
import { Check, X } from 'lucide-react';
import { useState } from 'react';
import { PlaylistAddToEntity } from '../playlist';
import { Button, Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle, Input, Label } from '../ui';

type TNetEditProps = {
	isOpen: boolean;
	onClose: () => void;
	net?: NetDTO;
	createAction?: (newNet: NetCreateDTO) => Promise<void>;
	editAction?: (net: NetDTO) => Promise<void>;
	isLoading?: boolean;
};

export function NetUDDialog({ isOpen, onClose, net, createAction, editAction, isLoading = false }: TNetEditProps) {
	const [isEditMode] = useState(!!net);

	const [name, setName] = useState(net?.name ?? '');
	const [defaultPlaylistId, setDefaultPlaylistId] = useState(net?.defaultPlaylist?.id ?? undefined);
	const [defaultPlaylist, setDefaultPlaylist] = useState(net?.defaultPlaylist ?? null);

	const isFormValid = name.trim() !== '' && (defaultPlaylistId ?? defaultPlaylist);

	return (
		<Dialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<DialogContent>
				<DialogHeader>
					<DialogTitle>{isEditMode ? 'Edit' : 'Create'} a Net</DialogTitle>
				</DialogHeader>

				<div className="flex flex-col gap-4">
					<div className="w-full space-y-1">
						<Label
							htmlFor="net-name"
							className="text-sm font-medium"
						>
							Net Name
						</Label>
						<Input
							id="net-name"
							value={name}
							onChange={(e) => setName(e.target.value)}
						/>
					</div>

					<PlaylistAddToEntity
						selectedPlaylistId={defaultPlaylistId}
						addPlaylistAction={setDefaultPlaylistId}
						setDefaultPlaylist={setDefaultPlaylist}
						removePlaylistAction={() => setDefaultPlaylistId(undefined)}
					/>
				</div>

				<DialogFooter>
					<Button
						variant="outline"
						onClick={onClose}
					>
						<X />
						Cancel
					</Button>

					{createAction && (
						<Button
							onClick={() => {
								void createAction({ name, defaultPlaylistId } as NetCreateDTO);
							}}
							disabled={!isFormValid || isLoading}
						>
							<Check />
							{isLoading ? 'Creating...' : 'Create'}
						</Button>
					)}
					{editAction && (
						<Button
							onClick={() => {
								void editAction({
									...net,
									name,
									defaultPlaylist: defaultPlaylistId ? defaultPlaylist : null,
								} as NetDTO);
							}}
							disabled={!isFormValid || isLoading}
						>
							<Check />
							{isLoading ? 'Saving...' : 'Save'}
						</Button>
					)}
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
