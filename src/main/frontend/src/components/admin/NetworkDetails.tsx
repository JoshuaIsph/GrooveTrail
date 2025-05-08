import { Plus, Save, Trash2 } from 'lucide-react';
import { useEffect, useState } from 'react';
import {
	AlertDialog,
	AlertDialogAction,
	AlertDialogCancel,
	AlertDialogContent,
	AlertDialogDescription,
	AlertDialogFooter,
	AlertDialogHeader,
	AlertDialogTitle,
	Button,
	Card,
	CardContent,
	CardHeader,
	CardTitle,
	Dialog,
	DialogContent,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	Input,
	Label,
	Tabs,
	TabsContent,
	TabsList,
	TabsTrigger,
	Textarea,
} from '../ui';

type TCluster = {
	id: string;
	name: string;
	description: string;
	roomCount: number;
};

type TNetworkDetailProps = {
	networkId: string;
};

export default function NetworkDetail({ networkId }: TNetworkDetailProps) {
	// Mock data - in a real app, this would be fetched from an API
	const [networkData, setNetworkData] = useState({
		id: networkId,
		name: '',
		description: '',
	});

	const [clusters, setClusters] = useState<TCluster[]>([]);

	useEffect(() => {
		const newNetworkData = {
			id: networkId,
			name: networkId === 'network-1' ? 'Headquarters' : networkId === 'network-2' ? 'Branch Office' : 'Retail Stores',
			description:
				networkId === 'network-1'
					? 'Main office building network'
					: networkId === 'network-2'
						? 'Secondary location network'
						: 'All retail locations',
		};
		setNetworkData(newNetworkData);

		const newClusters: TCluster[] = [
			...(networkId === 'network-1'
				? [
						{ id: 'cluster-1', name: 'Main Floor', description: 'First floor audio system', roomCount: 5 },
						{ id: 'cluster-2', name: 'Second Floor', description: 'Second floor audio system', roomCount: 7 },
						{ id: 'cluster-3', name: 'Conference Rooms', description: 'Meeting rooms audio system', roomCount: 3 },
					]
				: []),
			...(networkId === 'network-2'
				? [
						{ id: 'cluster-4', name: 'Office Area', description: 'Open office audio system', roomCount: 2 },
						{ id: 'cluster-5', name: 'Reception', description: 'Front desk and waiting area', roomCount: 1 },
					]
				: []),
			...(networkId === 'network-3'
				? [
						{ id: 'cluster-6', name: 'Downtown Store', description: 'City center location', roomCount: 3 },
						{ id: 'cluster-7', name: 'Mall Location', description: 'Shopping mall store', roomCount: 2 },
						{ id: 'cluster-8', name: 'Airport Store', description: 'Airport terminal location', roomCount: 1 },
						{ id: 'cluster-9', name: 'Suburban Store', description: 'Residential area location', roomCount: 2 },
						{ id: 'cluster-10', name: 'Outlet Store', description: 'Discount outlet location', roomCount: 2 },
					]
				: []),
		];
		setClusters(newClusters);
	}, [networkId]);

	const [showNewClusterDialog, setShowNewClusterDialog] = useState(false);
	const [newClusterName, setNewClusterName] = useState('');
	const [newClusterDescription, setNewClusterDescription] = useState('');

	const [showDeleteDialog, setShowDeleteDialog] = useState(false);
	const [clusterToDelete, setClusterToDelete] = useState<string | null>(null);

	const handleSaveNetwork = () => {
		// In a real app, this would save to an API
		console.log('Saving network:', networkData);
	};

	const handleCreateCluster = () => {
		if (newClusterName.trim()) {
			const newCluster: TCluster = {
				id: `cluster-${Date.now()}`,
				name: newClusterName,
				description: newClusterDescription,
				roomCount: 0,
			};

			setClusters([...clusters, newCluster]);
			setNewClusterName('');
			setNewClusterDescription('');
			setShowNewClusterDialog(false);
		}
	};

	const handleDeleteCluster = () => {
		if (clusterToDelete) {
			setClusters(clusters.filter((cluster) => cluster.id !== clusterToDelete));
			setClusterToDelete(null);
			setShowDeleteDialog(false);
		}
	};

	return (
		<div className="space-y-6">
			<Tabs defaultValue="details">
				<TabsList className="mb-4">
					<TabsTrigger value="details">Network Details</TabsTrigger>
					<TabsTrigger value="clusters">Clusters</TabsTrigger>
				</TabsList>

				<TabsContent
					value="details"
					className="space-y-4"
				>
					<div className="space-y-2">
						<Label htmlFor="network-name">Network Name</Label>
						<Input
							id="network-name"
							value={networkData.name}
							onChange={(e) => setNetworkData({ ...networkData, name: e.target.value })}
						/>
					</div>

					<div className="space-y-2">
						<Label htmlFor="network-description">Description</Label>
						<Textarea
							id="network-description"
							value={networkData.description}
							onChange={(e) => setNetworkData({ ...networkData, description: e.target.value })}
							rows={3}
						/>
					</div>

					<Button onClick={handleSaveNetwork}>
						<Save className="mr-2 h-4 w-4" />
						Save Changes
					</Button>
				</TabsContent>

				<TabsContent
					value="clusters"
					className="space-y-4"
				>
					<div className="flex items-center justify-between">
						<h3 className="text-lg font-medium">Clusters in this Network</h3>
						<Button onClick={() => setShowNewClusterDialog(true)}>
							<Plus className="mr-2 h-4 w-4" />
							Add Cluster
						</Button>
					</div>

					<div className="grid gap-4 sm:grid-cols-2">
						{clusters.map((cluster) => (
							<Card key={cluster.id}>
								<CardHeader className="pb-2">
									<div className="flex items-start justify-between">
										<CardTitle className="text-base">{cluster.name}</CardTitle>
										<Button
											variant="ghost"
											size="icon"
											onClick={() => {
												setClusterToDelete(cluster.id);
												setShowDeleteDialog(true);
											}}
										>
											<Trash2 className="h-4 w-4 text-destructive" />
										</Button>
									</div>
								</CardHeader>
								<CardContent>
									<p className="text-sm text-muted-foreground">{cluster.description}</p>
									<p className="mt-2 text-xs text-muted-foreground">{cluster.roomCount} rooms</p>
								</CardContent>
							</Card>
						))}
					</div>
				</TabsContent>
			</Tabs>

			<Dialog
				open={showNewClusterDialog}
				onOpenChange={setShowNewClusterDialog}
			>
				<DialogContent>
					<DialogHeader>
						<DialogTitle>Add New Cluster</DialogTitle>
					</DialogHeader>
					<div className="space-y-4 py-2">
						<div className="space-y-2">
							<Label htmlFor="cluster-name">Cluster Name</Label>
							<Input
								id="cluster-name"
								value={newClusterName}
								onChange={(e) => setNewClusterName(e.target.value)}
								placeholder="e.g., Third Floor"
							/>
						</div>
						<div className="space-y-2">
							<Label htmlFor="cluster-description">Description</Label>
							<Input
								id="cluster-description"
								value={newClusterDescription}
								onChange={(e) => setNewClusterDescription(e.target.value)}
								placeholder="e.g., Third floor audio system"
							/>
						</div>
					</div>
					<DialogFooter>
						<Button
							variant="outline"
							onClick={() => setShowNewClusterDialog(false)}
						>
							Cancel
						</Button>
						<Button onClick={handleCreateCluster}>Add Cluster</Button>
					</DialogFooter>
				</DialogContent>
			</Dialog>

			<AlertDialog
				open={showDeleteDialog}
				onOpenChange={setShowDeleteDialog}
			>
				<AlertDialogContent>
					<AlertDialogHeader>
						<AlertDialogTitle>Are you sure?</AlertDialogTitle>
						<AlertDialogDescription>
							This will permanently delete this cluster and remove it from the network. Any rooms associated with this
							cluster will need to be reassigned.
						</AlertDialogDescription>
					</AlertDialogHeader>
					<AlertDialogFooter>
						<AlertDialogCancel>Cancel</AlertDialogCancel>
						<AlertDialogAction
							onClick={handleDeleteCluster}
							className="bg-destructive text-destructive-foreground"
						>
							Delete
						</AlertDialogAction>
					</AlertDialogFooter>
				</AlertDialogContent>
			</AlertDialog>
		</div>
	);
}
