'use client';

import { cn } from '@/lib';
import { Edit, Network, Plus } from 'lucide-react';
import { useState } from 'react';
import {
	Button,
	Dialog,
	DialogContent,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	Input,
	Label,
	ScrollArea,
} from '../ui';

type TNetwork = {
	id: string;
	name: string;
	description: string;
	clusterCount: number;
};

type TNetworkListProps = {
	onNetworkSelect: (networkId: string | null) => void;
	selectedNetwork: string | null;
};

export default function NetworkList({ onNetworkSelect, selectedNetwork }: TNetworkListProps) {
	const [networks, setNetworks] = useState<TNetwork[]>([
		{
			id: 'network-1',
			name: 'Headquarters',
			description: 'Main office building network',
			clusterCount: 3,
		},
		{
			id: 'network-2',
			name: 'Branch Office',
			description: 'Secondary location network',
			clusterCount: 2,
		},
		{
			id: 'network-3',
			name: 'Retail Stores',
			description: 'All retail locations',
			clusterCount: 5,
		},
	]);

	const [showNewNetworkDialog, setShowNewNetworkDialog] = useState(false);
	const [newNetworkName, setNewNetworkName] = useState('');
	const [newNetworkDescription, setNewNetworkDescription] = useState('');

	const handleCreateNetwork = () => {
		if (newNetworkName.trim()) {
			const newNetwork: TNetwork = {
				id: `network-${Date.now()}`,
				name: newNetworkName,
				description: newNetworkDescription,
				clusterCount: 0,
			};

			setNetworks([...networks, newNetwork]);
			setNewNetworkName('');
			setNewNetworkDescription('');
			setShowNewNetworkDialog(false);
			onNetworkSelect(newNetwork.id);
		}
	};

	return (
		<div className="space-y-4">
			<div className="mb-3 flex items-center justify-between">
				<Input
					placeholder="Search networks..."
					className="mr-2 max-w-none flex-1"
				/>
				<Button
					size="sm"
					onClick={() => setShowNewNetworkDialog(true)}
				>
					<Plus className="mr-1 h-4 w-4" />
					New
				</Button>
			</div>

			<ScrollArea>
				<div className="space-y-2">
					{networks.map((network) => (
						<div
							key={network.id}
							className={cn(
								'group flex cursor-pointer items-start rounded-md px-3 py-2 hover:bg-muted',
								selectedNetwork === network.id && 'bg-muted'
							)}
							onClick={() => onNetworkSelect(network.id)}
						>
							<Network className="mr-2 mt-0.5 h-5 w-5 text-muted-foreground" />
							<div className="min-w-0 flex-1">
								<div className="font-medium">{network.name}</div>
								<div className="truncate text-sm text-muted-foreground">{network.description}</div>
								<div className="mt-1 text-xs text-muted-foreground">{network.clusterCount} clusters</div>
							</div>
							<Button
								variant="ghost"
								size="icon"
								className="opacity-0 group-hover:opacity-100"
								onClick={(e) => {
									e.stopPropagation();
									onNetworkSelect(network.id);
								}}
							>
								<Edit className="h-4 w-4" />
							</Button>
						</div>
					))}
				</div>
			</ScrollArea>

			<Dialog
				open={showNewNetworkDialog}
				onOpenChange={setShowNewNetworkDialog}
			>
				<DialogContent>
					<DialogHeader>
						<DialogTitle>Create New Network</DialogTitle>
					</DialogHeader>
					<div className="space-y-4 py-2">
						<div className="space-y-2">
							<Label htmlFor="network-name">Network Name</Label>
							<Input
								id="network-name"
								value={newNetworkName}
								onChange={(e) => setNewNetworkName(e.target.value)}
								placeholder="e.g., Headquarters"
							/>
						</div>
						<div className="space-y-2">
							<Label htmlFor="network-description">Description</Label>
							<Input
								id="network-description"
								value={newNetworkDescription}
								onChange={(e) => setNewNetworkDescription(e.target.value)}
								placeholder="e.g., Main office building network"
							/>
						</div>
					</div>
					<DialogFooter>
						<Button
							variant="outline"
							onClick={() => setShowNewNetworkDialog(false)}
						>
							Cancel
						</Button>
						<Button onClick={handleCreateNetwork}>Create Network</Button>
					</DialogFooter>
				</DialogContent>
			</Dialog>
		</div>
	);
}
