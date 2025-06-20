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
import { ClusterCreateDTO, ClusterDTO, ModeConfigDTO, PlaylistDTO } from '@/generated-skeleton-api';
import { Check, X } from 'lucide-react';
import { useEffect, useState } from 'react';
import { ModeConfigPanel } from '../modeConfig/ModeConfigPanel';
import { PlaylistAddToEntity } from '../playlist/PlaylistAddToEntity';

type TClusterDialogProps = {
	isOpen: boolean;
	cluster: ClusterDTO | null;
	netId: number;
	isNew: boolean;
	onClose: () => void;
	onSubmit: (dto: ClusterCreateDTO | ClusterDTO) => Promise<void>;
	isLoading?: boolean;
};

export function ClusterDialog({
	isOpen,
	cluster,
	netId,
	isNew,
	onClose,
	onSubmit,
	isLoading = false,
}: TClusterDialogProps) {
	const { isNetAdmin, isSysAdmin } = useUser();
	const [name, setName] = useState('');
	const [playlistId, setPlaylistId] = useState<number | undefined>(undefined);

	const [modeConfig, setModeConfig] = useState<ModeConfigDTO | undefined>(undefined);

	useEffect(() => {
		if (cluster && !isNew) {
			setName(cluster.name ?? '');
			setPlaylistId(cluster.defaultPlaylist?.id);
			setModeConfig(cluster.modeConfig ?? {});
		} else {
			setName('');
			setPlaylistId(undefined);
			setModeConfig(undefined);
		}
	}, [cluster, isNew]);

	const handleSubmit = () => {
		if (isNew) {
			const createDto: ClusterCreateDTO = {
				name,
				netId,
				playlistId: playlistId!,
			};
			void onSubmit(createDto);
		} else if (cluster) {
			const updateDto: ClusterDTO = {
				...cluster,
				name,
				defaultPlaylist: { id: playlistId } as PlaylistDTO,
				modeConfig,
			};
			void onSubmit(updateDto);
		}
	};

	return (
		<Dialog
			open={isOpen}
			onOpenChange={(o) => !o && onClose()}
		>
			<DialogContent className="sm:max-w-[600px]">
				<DialogHeader>
					<DialogTitle>{isNew ? 'Add' : 'Edit'} Cluster</DialogTitle>
				</DialogHeader>

				<div className="space-y-4">
					{(isNetAdmin() || isSysAdmin()) && (
						<>
							<div className="space-y-1">
								<Label htmlFor="cluster-name">Name</Label>
								<Input
									id="cluster-name"
									value={name}
									onChange={(e) => setName(e.target.value)}
								/>
							</div>

							<PlaylistAddToEntity
								selectedPlaylistId={playlistId}
								addPlaylistAction={(id) => setPlaylistId(id)}
								removePlaylistAction={() => setPlaylistId(undefined)}
								setDefaultPlaylist={(pl: PlaylistDTO | null) => setPlaylistId(pl?.id)}
							/>
						</>
					)}

					{!isNew && modeConfig !== undefined && (
						<ModeConfigPanel
							netId={netId}
							modeConfig={modeConfig}
							onSave={(cfg) => setModeConfig(cfg)}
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
						disabled={isLoading}
						type="button"
					>
						<Check /> {isNew ? (isLoading ? 'Creating...' : 'Create') : isLoading ? 'Saving...' : 'Save'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
