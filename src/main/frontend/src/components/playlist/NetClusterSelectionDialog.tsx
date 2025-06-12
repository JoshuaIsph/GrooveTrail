'use client';

import {
	Button,
	Dialog,
	DialogClose,
	DialogContent,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	Label,
	RadioGroup,
	RadioGroupItem,
} from '@/components/ui';
import type { ClusterDTO, NetDTO, PlaylistDTO } from '@/generated-skeleton-api';
import { useEffect, useState } from 'react';

export type TSelection = { type: 'net' | 'cluster'; id: number };

type TNetClusterSelectionDialogProps = {
	isOpen: boolean;
	onClose: () => void;
	playlist: PlaylistDTO;
	nets: NetDTO[];
	clusters: ClusterDTO[];
	onSelect: (sel: TSelection) => void;
	isLoading?: boolean;
};

export function NetClusterSelectionDialog({
	isOpen,
	onClose,
	playlist,
	nets,
	clusters,
	onSelect,
	isLoading = false,
}: TNetClusterSelectionDialogProps) {
	const [selectedValue, setSelectedValue] = useState<string>('');

	useEffect(() => {
		if (!isOpen) setSelectedValue('');
	}, [isOpen]);

	const handleConfirm = () => {
		if (!selectedValue) return;
		const [type, idStr] = selectedValue.split(':');
		const id = Number(idStr);
		onSelect({ type: type as 'net' | 'cluster', id });
	};

	return (
		<Dialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<DialogContent className="sm:max-w-[600px]">
				<DialogHeader>
					<DialogTitle>Play “{playlist.name}” on...</DialogTitle>
				</DialogHeader>

				<div>
					<RadioGroup
						value={selectedValue}
						onValueChange={setSelectedValue}
					>
						{nets.map((net) => (
							<div
								key={net.id}
								className="mb-4 last:mb-0"
							>
								<div className="flex items-center space-x-2 rounded-md border p-2">
									<RadioGroupItem
										value={`net:${net.id}`}
										id={`net:${net.id}`}
									/>
									<Label
										htmlFor={`net:${net.id}`}
										className="flex-1 cursor-pointer"
									>
										<div className="font-medium">{net.name}</div>
										<div className="text-sm text-muted-foreground">Play on the entire network</div>
									</Label>
								</div>

								<div className="ml-6 space-y-1 border-l border-muted pl-4">
									{clusters
										.filter((c) => c.netId === net.id)
										.map((cluster, idx, arr) => (
											<div
												key={cluster.id}
												className={`flex items-center space-x-2 ${idx < arr.length - 1 ? 'border-b border-muted pb-2' : ''} rounded-md p-2`}
											>
												<RadioGroupItem
													value={`cluster:${cluster.id}`}
													id={`cluster:${cluster.id}`}
												/>
												<Label
													htmlFor={`cluster:${cluster.id}`}
													className="flex-1 cursor-pointer"
												>
													<div className="font-medium">{cluster.name}</div>
													<div className="text-sm text-muted-foreground">
														{cluster.currentPlaylist ? `Now playing: ${cluster.currentPlaylist.name}` : 'Idle'}
													</div>
												</Label>
											</div>
										))}
								</div>
							</div>
						))}
					</RadioGroup>
				</div>

				<DialogFooter>
					<DialogClose asChild>
						<Button variant="outline">Cancel</Button>
					</DialogClose>
					<Button
						onClick={handleConfirm}
						disabled={!selectedValue || isLoading}
					>
						{isLoading ? 'Starting ' : 'Start '}Playback
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
