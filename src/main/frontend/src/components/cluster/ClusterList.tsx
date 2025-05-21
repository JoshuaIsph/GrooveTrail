'use client';

import {
	Badge,
	Button,
	Card,
	CardContent,
	Table,
	TableBody,
	TableCell,
	TableHead,
	TableHeader,
	TableRow,
	Tooltip,
	TooltipContent,
	TooltipProvider,
	TooltipTrigger,
} from '@/components/ui';
import type { ClusterDTO } from '@/generated-skeleton-api';
import { Cpu, PenLine, Plus, PiIcon as Raspberry, Trash2 } from 'lucide-react';
import { useState } from 'react';
import { ClusterDeleteDialog } from './ClusterDeleteDialog';
import { ClusterDialog } from './ClusterDialog';

type TClustersListProps = {
	clusters: ClusterDTO[];
	netId: number;
	onAddCluster: (cluster: ClusterDTO) => Promise<void>;
	onUpdateCluster: (cluster: ClusterDTO) => Promise<void>;
	onDeleteCluster: (clusterId: number) => Promise<void>;
};

export function ClustersList({ clusters, netId, onAddCluster, onUpdateCluster, onDeleteCluster }: TClustersListProps) {
	const [showAddDialog, setShowAddDialog] = useState(false);
	const [showEditDialog, setShowEditDialog] = useState(false);
	const [showDeleteDialog, setShowDeleteDialog] = useState(false);
	// const [showRaspberriesDialog, setShowRaspberriesDialog] = useState(false)
	const [selectedCluster, setSelectedCluster] = useState<ClusterDTO | null>(null);
	const [isLoading, setIsLoading] = useState(false);

	const handleAddCluster = async (cluster: ClusterDTO) => {
		setIsLoading(true);
		try {
			await onAddCluster({ ...cluster, id: undefined });
			setShowAddDialog(false);
		} catch (error) {
			console.error('Error adding cluster:', error);
		} finally {
			setIsLoading(false);
		}
	};

	const handleUpdateCluster = async (cluster: ClusterDTO) => {
		setIsLoading(true);
		try {
			await onUpdateCluster(cluster);
			setShowEditDialog(false);
		} catch (error) {
			console.error('Error updating cluster:', error);
		} finally {
			setIsLoading(false);
		}
	};

	const handleDeleteCluster = async () => {
		if (!selectedCluster?.id) return;

		setIsLoading(true);
		try {
			await onDeleteCluster(selectedCluster.id);
			setShowDeleteDialog(false);
		} catch (error) {
			console.error('Error deleting cluster:', error);
		} finally {
			setIsLoading(false);
		}
	};

	if (!clusters.length) {
		return (
			<Card>
				<CardContent className="flex flex-col items-center justify-center py-10">
					<Cpu className="mb-4 h-10 w-10 text-muted-foreground" />
					<p className="mb-4 text-muted-foreground">No clusters found</p>
					<Button onClick={() => setShowAddDialog(true)}>
						<Plus className="mr-2 h-4 w-4" />
						Add Cluster
					</Button>

					<ClusterDialog
						visible={showAddDialog}
						cluster={null}
						netId={netId}
						isNewCluster={true}
						onHide={() => setShowAddDialog(false)}
						onSubmit={handleAddCluster}
						isLoading={isLoading}
					/>
				</CardContent>
			</Card>
		);
	}

	return (
		<>
			<div className="mb-4 flex items-center justify-between">
				<h3 className="text-xl font-semibold">Clusters</h3>
				<Button onClick={() => setShowAddDialog(true)}>
					<Plus className="mr-2 h-4 w-4" />
					Add Cluster
				</Button>
			</div>

			<Card>
				<CardContent className="p-0">
					<Table>
						<TableHeader>
							<TableRow>
								<TableHead>ID</TableHead>
								<TableHead>Name</TableHead>
								<TableHead>Raspberries</TableHead>
								<TableHead>Playlists</TableHead>
								<TableHead className="text-right">Actions</TableHead>
							</TableRow>
						</TableHeader>
						<TableBody>
							{clusters.map((cluster) => (
								<TableRow key={cluster.id}>
									<TableCell className="font-medium">{cluster.id}</TableCell>
									<TableCell>{cluster.name}</TableCell>
									<TableCell>
										<TooltipProvider>
											<Tooltip>
												<TooltipTrigger asChild>
													<Badge variant="outline">
														{cluster.raspberryIds ? cluster.raspberryIds.size : 0} raspberries
													</Badge>
												</TooltipTrigger>
												<TooltipContent>
													<div className="text-xs">
														{cluster.raspberryIds &&
															Array.from(cluster.raspberryIds).map((id) => <div key={id}>Raspberry #{id}</div>)}
													</div>
												</TooltipContent>
											</Tooltip>
										</TooltipProvider>
									</TableCell>
									<TableCell>
										<div className="flex flex-col gap-1">
											{cluster.defaultPlaylist && (
												<div className="text-xs">
													Default: <span className="font-medium">{cluster.defaultPlaylist.name}</span>
												</div>
											)}
											{cluster.currentPlaylist && (
												<div className="text-xs">
													Current: <span className="font-medium">{cluster.currentPlaylist.name}</span>
												</div>
											)}
										</div>
									</TableCell>
									<TableCell className="text-right">
										<div className="flex justify-end gap-2">
											<Button
												variant="outline"
												size="sm"
												onClick={() => {
													setSelectedCluster(cluster);
													// setShowRaspberriesDialog(true)
												}}
											>
												<Raspberry className="mr-1 h-4 w-4" />
												Raspberries
											</Button>
											<Button
												variant="outline"
												size="sm"
												onClick={() => {
													setSelectedCluster(cluster);
													setShowEditDialog(true);
												}}
											>
												<PenLine className="h-4 w-4" />
												<span className="sr-only">Edit</span>
											</Button>
											<Button
												variant="destructive"
												size="sm"
												onClick={() => {
													setSelectedCluster(cluster);
													setShowDeleteDialog(true);
												}}
											>
												<Trash2 className="h-4 w-4" />
												<span className="sr-only">Delete</span>
											</Button>
										</div>
									</TableCell>
								</TableRow>
							))}
						</TableBody>
					</Table>
				</CardContent>
			</Card>

			{/* Dialogs */}
			<ClusterDialog
				visible={showAddDialog}
				cluster={null}
				netId={netId}
				isNewCluster={true}
				onHide={() => setShowAddDialog(false)}
				onSubmit={handleAddCluster}
				isLoading={isLoading}
			/>

			<ClusterDialog
				visible={showEditDialog}
				cluster={selectedCluster}
				netId={netId}
				isNewCluster={false}
				onHide={() => setShowEditDialog(false)}
				onSubmit={handleUpdateCluster}
				isLoading={isLoading}
			/>

			<ClusterDeleteDialog
				visible={showDeleteDialog}
				cluster={selectedCluster}
				onHide={() => setShowDeleteDialog(false)}
				onDelete={handleDeleteCluster}
				isLoading={isLoading}
			/>

			{/* <RaspberriesDialog
        visible={showRaspberriesDialog}
        cluster={selectedCluster}
        netId={netId}
        onHide={() => setShowRaspberriesDialog(false)}
      /> */}
		</>
	);
}
