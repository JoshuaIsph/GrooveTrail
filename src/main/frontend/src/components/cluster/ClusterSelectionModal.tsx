import { PlaylistResponseDTO } from '@/generated-skeleton-api';
import { useState } from 'react';
import {
	Button,
	Dialog,
	DialogContent,
	DialogDescription,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	Label,
	RadioGroup,
	RadioGroupItem,
} from '../ui';

type TCluster = {
	id: string;
	name: string;
	status: 'active' | 'inactive';
};

type TClusterSelectionModalProps = {
	isOpen: boolean;
	onClose: () => void;
	playlist: PlaylistResponseDTO;
};

export default function ClusterSelectionModal({ isOpen, onClose, playlist }: TClusterSelectionModalProps) {
	const [selectedCluster, setSelectedCluster] = useState<string | null>(null);

	const clusters: TCluster[] = [
		{ id: 'cluster-1', name: 'Main Floor', status: 'active' },
		{ id: 'cluster-2', name: 'Second Floor', status: 'active' },
		{ id: 'cluster-3', name: 'Conference Rooms', status: 'inactive' },
	];

	const handleStartPlayback = () => {
		if (selectedCluster) {
			// In a real app, this would trigger the playback
			console.log(`Starting playlist ${playlist.name} on cluster ${selectedCluster}`);
			onClose();
		}
	};

	return (
		<Dialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<DialogContent className="sm:max-w-md">
				<DialogHeader>
					<DialogTitle>Select Cluster for Playback</DialogTitle>
					<DialogDescription>Choose which cluster should play &quot;{playlist.name}&quot;</DialogDescription>
				</DialogHeader>

				<div className="py-4">
					<RadioGroup
						value={selectedCluster ?? ''}
						onValueChange={setSelectedCluster}
					>
						{clusters.map((cluster) => (
							<div
								key={cluster.id}
								className="mb-3 flex items-center space-x-2 rounded-md border p-2"
							>
								<RadioGroupItem
									value={cluster.id}
									id={cluster.id}
								/>
								<Label
									htmlFor={cluster.id}
									className="flex-1 cursor-pointer"
								>
									<div className="font-medium">{cluster.name}</div>
									<div className="text-sm text-muted-foreground">
										{cluster.status === 'active' ? 'Ready for playback' : 'No active playback'}
									</div>
								</Label>
							</div>
						))}
					</RadioGroup>
				</div>

				<DialogFooter>
					<Button
						variant="outline"
						onClick={onClose}
					>
						Cancel
					</Button>
					<Button
						onClick={handleStartPlayback}
						disabled={!selectedCluster}
					>
						Start Playback
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
