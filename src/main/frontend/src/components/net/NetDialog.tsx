'use client';

import {
	Button,
	Dialog,
	DialogClose,
	DialogContent,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	Input,
	Label,
} from '@/components/ui';
import { useUser } from '@/Contexts';
import { ModeConfigDTO, NetCreateDTO, NetDTO, PlaylistDTO } from '@/generated-skeleton-api';
import { Check, X } from 'lucide-react';
import { useEffect, useState } from 'react';
import { ModeConfigPanel } from '../modeConfig/ModeConfigPanel';
import { PlaylistAddToEntity } from '../playlist';

type TNetDialogProps = {
	isOpen: boolean;
	onClose: () => void;
	net?: NetDTO;
	createAction?: (newNet: NetCreateDTO) => Promise<void>;
	editAction?: (net: NetDTO) => Promise<void>;
	isLoading?: boolean;
};

export function NetDialog({ isOpen, onClose, net, createAction, editAction, isLoading = false }: TNetDialogProps) {
	const { isNetAdmin, isSysAdmin } = useUser();
	const isNew = !net;
	const canEditMeta = isNetAdmin() || isSysAdmin();

	const [name, setName] = useState('');
	const [playlistId, setPlaylistId] = useState<number | undefined>(undefined);
	const [defaultPlaylist, setDefaultPlaylist] = useState<PlaylistDTO | undefined>(undefined);
	const [modeConfig, setModeConfig] = useState<ModeConfigDTO | undefined>(undefined);

	useEffect(() => {
		if (!isNew && net) {
			setName(net.name ?? '');
			setPlaylistId(net.defaultPlaylist?.id);
			setDefaultPlaylist(net.defaultPlaylist ?? undefined);
			setModeConfig(net.modeConfig ?? {});
		} else {
			setName('');
			setPlaylistId(undefined);
			setDefaultPlaylist(undefined);
			setModeConfig(undefined);
		}
	}, [isNew, net]);

	const isFormValid = name.trim() !== '' && (playlistId !== undefined || defaultPlaylist !== undefined);

	const handleSubmit = () => {
		if (isNew && createAction) {
			const newNet: NetCreateDTO = {
				name,
				defaultPlaylistId: playlistId!,
			};
			void createAction(newNet);
		} else if (net && editAction) {
			const updatedNet: NetDTO = {
				...net,
				name,
				defaultPlaylist: playlistId ? defaultPlaylist : undefined,
				modeConfig,
			};
			void editAction(updatedNet);
		}
	};

	return (
		<Dialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<DialogContent className="sm:max-w-[600px]">
				<DialogHeader>
					<DialogTitle>{isNew ? 'Create' : 'Edit'} Net</DialogTitle>
				</DialogHeader>

				<div className="space-y-4">
					{canEditMeta && (
						<>
							<div className="space-y-1">
								<Label htmlFor="net-name">Net Name</Label>
								<Input
									id="net-name"
									value={name}
									onChange={(e) => setName(e.target.value)}
								/>
							</div>

							<PlaylistAddToEntity
								selectedPlaylistId={playlistId}
								addPlaylistAction={setPlaylistId}
								removePlaylistAction={() => setPlaylistId(undefined)}
								setDefaultPlaylist={(pl: PlaylistDTO | null) => setDefaultPlaylist(pl ?? undefined)}
							/>
						</>
					)}

					{!isNew && modeConfig !== undefined && (
						<ModeConfigPanel
							netId={net?.id ?? 0}
							isInNet
							modeConfig={modeConfig}
							onSave={setModeConfig}
						/>
					)}
				</div>

				<DialogFooter>
					<DialogClose asChild>
						<Button
							variant="outline"
							type="button"
						>
							<X /> Cancel
						</Button>
					</DialogClose>
					<Button
						onClick={handleSubmit}
						disabled={!isFormValid || isLoading}
						type="button"
					>
						<Check /> {isNew ? (isLoading ? 'Creating...' : 'Create') : isLoading ? 'Saving...' : 'Save'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
