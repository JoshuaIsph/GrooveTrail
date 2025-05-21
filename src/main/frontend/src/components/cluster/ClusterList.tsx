'use client';

import {
	Button,
	Card,
	CardContent,
	Table,
	TableBody,
	TableCell,
	TableHead,
	TableHeader,
	TableRow,
} from '@/components/ui';
import { ClusterCreateDTO, ClusterDTO } from '@/generated-skeleton-api';
import { Grape, PenLine, Plus, Trash2 } from 'lucide-react';
import { Fragment, useState } from 'react';
import { RaspberriesSection } from '../raspberries/RaspberriesSection';
import { ClusterDeleteDialog } from './ClusterDeleteDialog';
import { ClusterDialog } from './ClusterDialog';

type TClusterListProps = {
	clusters: ClusterDTO[];
	netId: number;
	onAddCluster: (c: ClusterCreateDTO) => Promise<void>;
	onUpdateCluster: (c: ClusterDTO) => Promise<void>;
	onDeleteCluster: (id: number) => Promise<void>;
};

export function ClustersList({ clusters, netId, onAddCluster, onUpdateCluster, onDeleteCluster }: TClusterListProps) {
	const [showAdd, setShowAdd] = useState(false);
	const [showEdit, setShowEdit] = useState(false);
	const [showDelete, setShowDelete] = useState(false);
	const [selected, setSelected] = useState<ClusterDTO | null>(null);
	const [isLoading, setIsLoading] = useState(false);
	const [expandedId, setExpandedId] = useState<number | null>(null);

	const handleAdd = async (data: ClusterCreateDTO) => {
		setIsLoading(true);
		try {
			await onAddCluster(data);
			setShowAdd(false);
		} finally {
			setIsLoading(false);
		}
	};

	const handleUpdate = async (data: ClusterDTO) => {
		setIsLoading(true);
		try {
			await onUpdateCluster(data);
			setShowEdit(false);
		} finally {
			setIsLoading(false);
		}
	};

	const handleDelete = async () => {
		if (!selected?.id) return;
		setIsLoading(true);
		try {
			await onDeleteCluster(selected.id);
			setShowDelete(false);
		} finally {
			setIsLoading(false);
		}
	};

	return (
		<>
			<div className="mb-4 flex">
				<Button
					className="max-md:w-full"
					onClick={() => setShowAdd(true)}
				>
					<Plus /> Add Cluster
				</Button>
			</div>

			<div className="space-y-4 md:hidden">
				{clusters.map((cluster) => {
					const isExpanded = expandedId === cluster.id;
					return (
						<Card
							key={cluster.id}
							className="overflow-hidden"
						>
							<CardContent>
								<div className="flex items-start justify-between">
									<div className="space-y-1">
										<h3 className="font-medium">{cluster.name}</h3>
										<div className="text-sm text-muted-foreground">Default: {cluster.defaultPlaylist?.name ?? '—'}</div>
										<div className="text-xs text-muted-foreground">
											{cluster.modeConfig?.eco && <div>Eco Mode: On</div>}
											{cluster.modeConfig?.nightMode && <div>Night Mode: On</div>}
											{cluster.modeConfig?.assignedTimedPlaybacks &&
												cluster.modeConfig?.assignedTimedPlaybacks?.length > 0 && (
													<div>Playbacks: {cluster.modeConfig.assignedTimedPlaybacks.length}</div>
												)}
										</div>
										<div className="text-sm text-muted-foreground">Raspberries: {cluster.raspberryIds?.size ?? 0}</div>
									</div>
									<div className="flex flex-col space-y-2">
										<Button
											size="sm"
											variant="outline"
											onClick={() => setExpandedId(isExpanded ? null : cluster.id!)}
										>
											<Grape className="mr-1 h-4 w-4" />
											Raspberries
										</Button>
										<Button
											size="sm"
											variant="outline"
											onClick={() => {
												setSelected(cluster);
												setShowEdit(true);
											}}
										>
											<PenLine />
										</Button>
										<Button
											size="sm"
											variant="destructive"
											onClick={() => {
												setSelected(cluster);
												setShowDelete(true);
											}}
										>
											<Trash2 />
										</Button>
									</div>
								</div>

								{isExpanded && (
									<div className="mt-4">
										<RaspberriesSection clusterId={cluster.id!} />
									</div>
								)}
							</CardContent>
						</Card>
					);
				})}
			</div>

			<div className="hidden overflow-x-auto rounded-md border md:block">
				<Table className="min-w-[600px]">
					<TableHeader>
						<TableRow>
							<TableHead>Name</TableHead>
							<TableHead>Default Playlist</TableHead>
							<TableHead>Mode Config</TableHead>
							<TableHead># Raspberries</TableHead>
							<TableHead className="text-right">Actions</TableHead>
						</TableRow>
					</TableHeader>
					<TableBody>
						{clusters.map((cluster) => {
							const isExpanded = expandedId === cluster.id;
							return (
								<Fragment key={cluster.id}>
									<TableRow>
										<TableCell>{cluster.name}</TableCell>
										<TableCell>{cluster.defaultPlaylist?.name ?? '—'}</TableCell>
										<TableCell>
											<div className="flex flex-col gap-1 text-xs">
												{cluster.modeConfig?.eco && <div>Eco Mode: On</div>}
												{cluster.modeConfig?.nightMode && <div>Night Mode: On</div>}
												{cluster.modeConfig?.assignedTimedPlaybacks &&
													cluster.modeConfig?.assignedTimedPlaybacks?.length > 0 && (
														<div>Playbacks: {cluster.modeConfig.assignedTimedPlaybacks.length}</div>
													)}
											</div>
										</TableCell>
										<TableCell>{cluster.raspberryIds?.size ?? 0}</TableCell>
										<TableCell className="flex justify-end space-x-2">
											<Button
												size="sm"
												variant="outline"
												onClick={() => setExpandedId(isExpanded ? null : cluster.id!)}
											>
												<Grape className="h-4 w-4" />
												Raspberries
											</Button>
											<Button
												size="sm"
												variant="outline"
												onClick={() => {
													setSelected(cluster);
													setShowEdit(true);
												}}
											>
												<PenLine />
											</Button>
											<Button
												size="sm"
												variant="destructive"
												onClick={() => {
													setSelected(cluster);
													setShowDelete(true);
												}}
											>
												<Trash2 />
											</Button>
										</TableCell>
									</TableRow>

									{isExpanded && (
										<TableRow className="bg-muted">
											<TableCell colSpan={5}>
												<RaspberriesSection clusterId={cluster.id!} />
											</TableCell>
										</TableRow>
									)}
								</Fragment>
							);
						})}
					</TableBody>
				</Table>
			</div>

			<ClusterDialog
				isOpen={showAdd}
				cluster={null}
				netId={netId}
				isNew
				onClose={() => setShowAdd(false)}
				onSubmit={async (dto) => {
					await handleAdd(dto as ClusterCreateDTO);
				}}
				isLoading={isLoading}
			/>
			<ClusterDialog
				isOpen={showEdit}
				cluster={selected}
				netId={netId}
				isNew={false}
				onClose={() => setShowEdit(false)}
				onSubmit={handleUpdate}
				isLoading={isLoading}
			/>
			<ClusterDeleteDialog
				isOpen={showDelete}
				cluster={selected}
				onClose={() => setShowDelete(false)}
				deleteAction={handleDelete}
				isLoading={isLoading}
			/>
		</>
	);
}
