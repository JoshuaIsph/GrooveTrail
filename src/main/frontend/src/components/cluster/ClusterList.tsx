'use client';

import {
	Button,
	Card,
	CardContent,
	Checkbox,
	Dialog,
	DialogClose,
	DialogContent,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	DropdownMenu,
	DropdownMenuContent,
	DropdownMenuItem,
	DropdownMenuSeparator,
	DropdownMenuTrigger,
	Input,
	Label,
	Select,
	SelectContent,
	SelectItem,
	SelectTrigger,
	SelectValue,
	Table,
	TableBody,
	TableCell,
	TableHead,
	TableHeader,
	TableRow,
} from '@/components/ui';
import { ClusterControllerApi, ClusterCreateDTO, ClusterDTO, RaspberryDTO } from '@/generated-skeleton-api';
import { GitBranch, GitMerge, Grape, MoreHorizontal, PenLine, Plus, Trash2 } from 'lucide-react';
import { Fragment, useMemo, useState } from 'react';
import { PlaylistAddToEntity } from '../playlist';
import { RaspberriesSection } from '../raspberries/RaspberriesSection';
import { ClusterDeleteDialog } from './ClusterDeleteDialog';
import { ClusterDialog } from './ClusterDialog';

type TClusterListProps = {
	clusters: ClusterDTO[];
	netId: number;
	onAddCluster: (c: ClusterCreateDTO) => Promise<void>;
	onUpdateCluster: (c: ClusterDTO) => Promise<void>;
	onDeleteCluster: (id: number) => Promise<void>;
	onMergeCluster: (sourceClusterId: number, targetClusterId: number, useSourcePlaylist?: boolean) => Promise<void>;
	onSplitCluster: (
		sourceClusterId: number,
		raspberryIds: Set<number>,
		clusterCreateDTO: ClusterCreateDTO,
		useSourcePlaylist?: boolean
	) => Promise<void>;
};

export function ClustersList({
	clusters,
	netId,
	onAddCluster,
	onUpdateCluster,
	onDeleteCluster,
	onMergeCluster,
	onSplitCluster,
}: TClusterListProps) {
	const [showAdd, setShowAdd] = useState(false);
	const [showEdit, setShowEdit] = useState(false);
	const [showDelete, setShowDelete] = useState(false);
	const [selected, setSelected] = useState<ClusterDTO | null>(null);
	const [isLoading, setIsLoading] = useState(false);
	const [expandedId, setExpandedId] = useState<number | null>(null);

	const [showMerge, setShowMerge] = useState(false);
	const [mergeTargetId, setMergeTargetId] = useState<number | undefined>(undefined);
	const [useSourcePlaylistForMerge, setUseSourcePlaylistForMerge] = useState(false);

	const [showSplit, setShowSplit] = useState(false);
	const [splitSelection, setSplitSelection] = useState<Set<number>>(new Set());
	const [newClusterName, setNewClusterName] = useState('');
	const [newClusterPlaylistId, setNewClusterPlaylistId] = useState<number | undefined>(undefined);
	const [useSourcePlaylistForSplit, setUseSourcePlaylistForSplit] = useState(false);
	const [raspsInSelected, setRaspsInSelected] = useState<RaspberryDTO[]>([]);
	const [openMenuId, setOpenMenuId] = useState<number | null>(null);

	const clusterApi = useMemo(() => new ClusterControllerApi(), []);

	const openMerge = (source: ClusterDTO) => {
		setSelected(source);
		setMergeTargetId(undefined);
		setUseSourcePlaylistForMerge(false);
		setShowMerge(true);
	};

	const openSplit = async (source: ClusterDTO) => {
		setSelected(source);
		setNewClusterName(`${source.name}-split`);
		setNewClusterPlaylistId(source.defaultPlaylist?.id);
		setUseSourcePlaylistForSplit(false);
		setSplitSelection(new Set());
		try {
			const res = await clusterApi.getAllRaspberriesByCluster({ id: source.id! });
			setRaspsInSelected(res.data);
		} catch (e) {
			console.error(e);
			setRaspsInSelected([]);
		}
		setShowSplit(true);
	};

	const handleAdd = async (dto: ClusterCreateDTO) => {
		setIsLoading(true);
		try {
			await onAddCluster(dto);
			setShowAdd(false);
		} finally {
			setIsLoading(false);
		}
	};

	const handleUpdate = async (dto: ClusterDTO) => {
		setIsLoading(true);
		try {
			await onUpdateCluster(dto);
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

	const handleMerge = async () => {
		if (!selected?.id || !mergeTargetId) return;
		await onMergeCluster(selected.id, mergeTargetId, useSourcePlaylistForMerge);
		setShowMerge(false);
	};

	const handleSplit = async () => {
		if (!selected?.id || splitSelection.size === 0) return;
		await onSplitCluster(
			selected.id,
			splitSelection,
			{ name: newClusterName, netId, playlistId: newClusterPlaylistId! },
			useSourcePlaylistForSplit
		);
		setShowSplit(false);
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

			{clusters.length === 0 ? (
				<div className="flex h-10 items-center justify-center">
					<p className="text-muted-foreground">No clusters found.</p>
				</div>
			) : (
				<>
					<div className="space-y-4 md:hidden">
						{clusters.map((cluster) => {
							const isExpanded = expandedId === cluster.id;
							return (
								<Card
									key={cluster.id}
									className="overflow-hidden"
								>
									<CardContent>
										<div className="flex justify-between">
											<div>
												<h3 className="mb-1 font-medium">{cluster.name}</h3>
												<div className="text-sm text-muted-foreground">
													Default: {cluster.defaultPlaylist?.name ?? '—'}
												</div>
												<div className="mt-4 space-y-1 text-xs text-muted-foreground">
													{cluster.modeConfig && (
														<div>
															Eco Mode:{' '}
															{cluster.modeConfig.eco === true
																? 'On'
																: cluster.modeConfig.eco === false
																	? 'Off'
																	: 'Inherited'}
														</div>
													)}
													{cluster.modeConfig && (
														<div>
															Night Mode:{' '}
															{cluster.modeConfig.nightMode === true
																? 'On'
																: cluster.modeConfig.nightMode === false
																	? 'Off'
																	: 'Inherited'}
														</div>
													)}
												</div>
											</div>
											<div className="flex flex-col space-y-2">
												<Button
													size="sm"
													variant="outline"
													onClick={() => setExpandedId(isExpanded ? null : cluster.id!)}
												>
													<Grape className="mr-1 h-4 w-4" /> Raspberries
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
												<Button
													size="sm"
													variant="outline"
													onClick={() => openMerge(cluster)}
													disabled={clusters.length <= 1}
												>
													<GitMerge /> Merge
												</Button>
												<Button
													size="sm"
													variant="outline"
													onClick={() => void openSplit(cluster)}
												>
													<GitBranch /> Split
												</Button>
											</div>
										</div>

										{isExpanded && (
											<div className="mt-4">
												<RaspberriesSection
													clusterId={cluster.id!}
													contextNetId={cluster.netId!}
												/>
											</div>
										)}
									</CardContent>
								</Card>
							);
						})}
					</div>

					<div className="hidden overflow-x-auto rounded-md md:block">
						<Table className="min-w-[700px]">
							<TableHeader>
								<TableRow>
									<TableHead>Name</TableHead>
									<TableHead>Default Playlist</TableHead>
									<TableHead>Modes</TableHead>
									<TableHead>Raspberries</TableHead>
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
														{cluster.modeConfig && (
															<div>
																Eco Mode:{' '}
																{cluster.modeConfig.eco === true
																	? 'On'
																	: cluster.modeConfig.eco === false
																		? 'Off'
																		: 'Inherited'}
															</div>
														)}
														{cluster.modeConfig && (
															<div>
																Night Mode:{' '}
																{cluster.modeConfig.nightMode === true
																	? 'On'
																	: cluster.modeConfig.nightMode === false
																		? 'Off'
																		: 'Inherited'}
															</div>
														)}
														{cluster.modeConfig?.assignedTimedPlaybacks &&
															cluster.modeConfig?.assignedTimedPlaybacks?.length > 0 && (
																<div>Playbacks: {cluster.modeConfig.assignedTimedPlaybacks.length}</div>
															)}
													</div>
												</TableCell>
												{/* @ts-expect-error: allow .length on Set<number> */}
												<TableCell>{cluster.raspberryIds?.length ?? 0}</TableCell>
												<TableCell className="flex justify-end space-x-2">
													<Button
														size="sm"
														variant="outline"
														onClick={() => setExpandedId(isExpanded ? null : cluster.id!)}
													>
														<Grape className="h-4 w-4" /> Raspberries
													</Button>

													<div className="hidden md:block">
														<DropdownMenu
															open={openMenuId === cluster.id}
															onOpenChange={(isOpen) => setOpenMenuId(isOpen ? cluster.id! : null)}
														>
															<DropdownMenuTrigger asChild>
																<Button
																	size="sm"
																	variant="outline"
																>
																	<MoreHorizontal />
																</Button>
															</DropdownMenuTrigger>
															<DropdownMenuContent align="end">
																<DropdownMenuItem
																	onClick={() => {
																		setOpenMenuId(null);
																		setSelected(cluster);
																		setShowEdit(true);
																	}}
																>
																	<PenLine className="mr-2 h-4 w-4" /> Edit
																</DropdownMenuItem>
																<DropdownMenuItem
																	onClick={() => {
																		setOpenMenuId(null);
																		openMerge(cluster);
																	}}
																	disabled={clusters.length <= 1}
																>
																	<GitMerge className="mr-2 h-4 w-4" /> Merge
																</DropdownMenuItem>
																<DropdownMenuItem
																	onClick={() => {
																		setOpenMenuId(null);
																		void openSplit(cluster);
																	}}
																>
																	<GitBranch className="mr-2 h-4 w-4" /> Split
																</DropdownMenuItem>

																<DropdownMenuSeparator />

																<DropdownMenuItem
																	className="text-destructive"
																	onClick={() => {
																		setOpenMenuId(null);
																		setSelected(cluster);
																		setShowDelete(true);
																	}}
																>
																	<Trash2 className="mr-2 h-4 w-4 text-destructive" />
																	Delete
																</DropdownMenuItem>
															</DropdownMenuContent>
														</DropdownMenu>
													</div>
												</TableCell>
											</TableRow>
											{isExpanded && (
												<TableRow className="bg-muted">
													<TableCell colSpan={5}>
														<RaspberriesSection
															clusterId={cluster.id!}
															contextNetId={cluster.netId!}
														/>
													</TableCell>
												</TableRow>
											)}
										</Fragment>
									);
								})}
							</TableBody>
						</Table>
					</div>
				</>
			)}

			<ClusterDialog
				isOpen={showAdd}
				cluster={null}
				netId={netId}
				isNew
				onClose={() => setShowAdd(false)}
				onSubmit={async (dto) => await handleAdd(dto as ClusterCreateDTO)}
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

			<Dialog
				open={showMerge}
				onOpenChange={(o) => !o && setShowMerge(false)}
			>
				<DialogContent className="sm:max-w-[400px]">
					<DialogHeader>
						<DialogTitle>Merge Clusters</DialogTitle>
					</DialogHeader>
					<div className="space-y-4">
						<div className="space-y-1">
							<Label htmlFor="target-cluster">
								Target Cluster
								<span className="text-sm text-muted-foreground">(merge into)</span>
							</Label>
							<Select
								value={mergeTargetId ? String(mergeTargetId) : ''}
								onValueChange={(val) => setMergeTargetId(Number(val))}
							>
								<SelectTrigger
									className="w-full"
									id="target-cluster"
								>
									<SelectValue placeholder="Select target cluster" />
								</SelectTrigger>
								<SelectContent>
									{clusters
										.filter((c) => c.id !== selected?.id)
										.map((c) => (
											<SelectItem
												key={c.id}
												value={String(c.id!)}
											>
												{c.name}
											</SelectItem>
										))}
								</SelectContent>
							</Select>
						</div>
						<div className="flex items-center gap-2">
							<Checkbox
								id="use-source-playlist-merge"
								checked={useSourcePlaylistForMerge}
								onCheckedChange={(checked) => setUseSourcePlaylistForMerge(checked === true)}
							/>
							<Label htmlFor="use-source-playlist-merge">Use source’s playlist</Label>
						</div>
					</div>
					<DialogFooter>
						<DialogClose asChild>
							<Button variant="outline">Cancel</Button>
						</DialogClose>
						<Button
							onClick={() => void handleMerge()}
							disabled={!mergeTargetId}
						>
							Merge
						</Button>
					</DialogFooter>
				</DialogContent>
			</Dialog>

			<Dialog
				open={showSplit}
				onOpenChange={(o) => !o && setShowSplit(false)}
			>
				<DialogContent className="sm:max-w-[500px]">
					<DialogHeader>
						<DialogTitle>Split Cluster</DialogTitle>
					</DialogHeader>
					<div className="space-y-4">
						<div className="space-y-1">
							<Label htmlFor="new-cluster-name">New Cluster Name</Label>
							<Input
								id="new-cluster-name"
								value={newClusterName}
								onChange={(e) => setNewClusterName(e.target.value)}
							/>
						</div>
						<div className="space-y-1">
							<Label>Move which raspberries?</Label>
							<div className="max-h-40 space-y-2 overflow-y-auto rounded border p-2">
								{raspsInSelected.map((r) => (
									<div
										key={r.id}
										className="flex items-center gap-2"
									>
										<Checkbox
											checked={splitSelection.has(r.id!)}
											onCheckedChange={(checked) => {
												const s = new Set(splitSelection);
												if (checked) s.add(r.id!);
												else s.delete(r.id!);
												setSplitSelection(s);
											}}
										/>
										<span>{r.ipAddress}</span>
									</div>
								))}
							</div>
						</div>

						<Label className="text-sm font-medium">Playlist for new cluster</Label>
						<PlaylistAddToEntity
							selectedPlaylistId={newClusterPlaylistId}
							addPlaylistAction={(pid) => setNewClusterPlaylistId(pid)}
							removePlaylistAction={() => setNewClusterPlaylistId(undefined)}
							setDefaultPlaylist={(pl) => setNewClusterPlaylistId(pl?.id)}
						/>

						<div className="flex items-center gap-2">
							<Checkbox
								id="use-source-playlist-split"
								checked={useSourcePlaylistForSplit}
								onCheckedChange={(checked) => setUseSourcePlaylistForSplit(checked === true)}
							/>

							<Label htmlFor="use-source-playlist-split">Use source’s playlist</Label>
						</div>
					</div>
					<DialogFooter>
						<DialogClose asChild>
							<Button variant="outline">Cancel</Button>
						</DialogClose>
						<Button
							onClick={() => void handleSplit()}
							disabled={!newClusterName || splitSelection.size === 0}
						>
							Split
						</Button>
					</DialogFooter>
				</DialogContent>
			</Dialog>
		</>
	);
}
