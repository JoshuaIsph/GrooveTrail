'use client';

import {
	Button,
	Card,
	CardContent,
	CardHeader,
	CardTitle,
	Tabs,
	TabsContent,
	TabsList,
	TabsTrigger,
	Tooltip,
	TooltipContent,
	TooltipProvider,
	TooltipTrigger,
} from '@/components/ui';
import { useUser } from '@/Contexts';
import {
	BuildingControllerApi,
	ClusterControllerApi,
	ClusterCreateDTO,
	ClusterDTO,
	NetControllerApi,
	TimedPlaybackControllerApi,
	TimedPlaybackCreateDTO,
	TimedPlaybackDTO,
	UserxDTO,
	type BuildingDTO,
	type ModeConfigDTO,
	type NetDTO,
} from '@/generated-skeleton-api';
import { stateColorMap } from '@/lib';
import { formatDuration, registerRefetchHandler } from '@/utilities';
import { ArrowLeft, Building, Clock, Cpu, PenLine, Settings, Users } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { NavLink, useNavigate, useParams } from 'react-router-dom';
import { toast } from 'sonner';
import { BuildingsList } from '../buildings';
import { ClustersList } from '../cluster/ClusterList';
import { ModeConfigPanel } from '../modeConfig/ModeConfigPanel';
import { TimedPlaybacksList } from '../modeConfig/TimedPlaybacksList';
import { MembersSection } from './MembersSection';
import NetDeleteDialog from './NetDeleteDialog';
import { NetUDDialog } from './NetUDDialog';

export function NetDetailsPage() {
	const { id } = useParams();
	const navigate = useNavigate();
	const { isNetAdmin, isSysAdmin } = useUser();

	const netControllerApi = useMemo(() => new NetControllerApi(), []);
	const clusterControllerApi = useMemo(() => new ClusterControllerApi(), []);
	const buildingControllerApi = useMemo(() => new BuildingControllerApi(), []);
	const timedPlaybackControllerApi = useMemo(() => new TimedPlaybackControllerApi(), []);

	const [net, setNet] = useState<NetDTO | null>(null);
	const [buildings, setBuildings] = useState<BuildingDTO[]>([]);
	const [clusters, setClusters] = useState<ClusterDTO[]>([]);
	const [timedPlaybacks, setTimedPlaybacks] = useState<TimedPlaybackDTO[]>([]);
	const [members, setMembers] = useState<UserxDTO[]>([]);
	const [loading, setLoading] = useState(true);

	const [showEditModal, setShowEditModal] = useState(false);
	const [showDeleteModal, setShowDeleteModal] = useState(false);

	const fetchBuildings = useCallback(async () => {
		try {
			const res = await buildingControllerApi.getBuildingsByNet({ netId: Number(id) });
			setBuildings(res.data);
		} catch (error) {
			console.error('Error fetching buildings:', error);
			toast.error('Error fetching buildings');
		}
	}, [buildingControllerApi, id]);

	const fetchClusters = useCallback(
		async (netId: number) => {
			if (!netId) return;
			try {
				const res = await clusterControllerApi.getClustersByNet({ netId: netId });
				setClusters(res.data);
			} catch (error) {
				console.error('Error fetching clusters:', error);
				toast.error('Error fetching clusters');
			}
		},
		[clusterControllerApi]
	);

	const fetchTimedPlaybacks = useCallback(async () => {
		try {
			const res = await timedPlaybackControllerApi.getTimedPlaybackByNet({ netId: Number(id) });
			setTimedPlaybacks(res.data);
		} catch (error) {
			console.error('Error fetching timed playbacks:', error);
			toast.error('Error fetching timed playbacks');
		}
	}, [timedPlaybackControllerApi, id]);

	const fetchMembers = useCallback(
		async (netId: number) => {
			try {
				const res = await netControllerApi.getMembersOfNetById({ id: netId });
				setMembers(res.data?.members ?? []);
			} catch (error) {
				console.error('Error fetching members:', error);
				toast.error('Error fetching members');
			}
		},
		[netControllerApi]
	);

	const refetchNetAndMembers = useCallback(async () => {
		if (!id) return;

		try {
			const res = await netControllerApi.getNetById({ id: Number(id) });
			setNet(res.data);

			await fetchMembers(Number(id));
		} catch (err) {
			console.error('Failed to refetch net + members from SSE', err);
		}
	}, [id, netControllerApi, fetchMembers]);

	useEffect(() => {
		if (!id) return;

		const unregisterBuilding = registerRefetchHandler('BUILDING', () => {
			void fetchBuildings();
		});

		const unregisterCluster = registerRefetchHandler('CLUSTER', () => {
			void fetchClusters(Number(id));
		});

		const unregisterTP = registerRefetchHandler('TIMED_PLAYBACK', () => {
			void fetchTimedPlaybacks();
		});

		const unregisterNet = registerRefetchHandler('NET', (refetchId, action) => {
			if (Number(id) !== refetchId) return;

			if (action === 'DELETE') {
				console.info('[SSE] Net was deleted — redirecting to home');
				void navigate('/admin');
				return;
			}

			void refetchNetAndMembers();
		});

		return () => {
			unregisterBuilding();
			unregisterCluster();
			unregisterTP();
			unregisterNet();
		};
	}, [id, navigate, fetchBuildings, fetchClusters, fetchTimedPlaybacks, refetchNetAndMembers]);

	useEffect(() => {
		const fetchNet = async () => {
			setLoading(true);
			try {
				if (!id) return;

				const res = await netControllerApi.getNetById({ id: Number(id) });
				setNet(res.data);

				await fetchBuildings();
				await fetchClusters(Number(id));
				await fetchTimedPlaybacks();
				await fetchMembers(Number(id));
			} catch (err) {
				console.error('Failed to load net', err);
			} finally {
				setLoading(false);
			}
		};

		void fetchNet();
	}, [id, netControllerApi, fetchBuildings, fetchClusters, fetchMembers, fetchTimedPlaybacks]);

	const editAction = async (net: NetDTO) => {
		if (!net.id) return;

		try {
			const res = await netControllerApi.updateNet({ id: net.id, netDTO: net });
			setNet(res.data);
			toast.success('Net updated successfully');
		} catch (error) {
			console.error('Error saving net:', error);
			toast.error('Error saving net');
		} finally {
			setShowEditModal(false);
		}
	};

	const deleteAction = async () => {
		if (!net?.id) return;

		try {
			await netControllerApi.deleteNet({ id: net?.id });
			await navigate('/admin/networks');
			toast.success('Net deleted successfully');
		} catch (error) {
			console.error('Error deleting net:', error);
			toast.error('Error deleting net');
		} finally {
			setShowDeleteModal(false);
		}
	};

	const updateModeConfig = async (modeConfig: ModeConfigDTO) => {
		if (!net?.id) return;

		try {
			const updatedNet = { ...net, modeConfig };
			const res = await netControllerApi.updateNet({ id: net.id, netDTO: updatedNet });
			setNet(res.data);
			toast.success('Net mode configuration updated successfully');
		} catch (error) {
			console.error('Error updating mode config:', error);
			toast.error('Error updating net mode configuration');
		}
	};

	const handleAddBuilding = async (building: BuildingDTO) => {
		if (!net?.id) return;
		try {
			const res = await buildingControllerApi.createBuilding({ buildingCreateDTO: { netId: Number(id), ...building } });
			setBuildings([...buildings, res.data]);
			toast.success('Building added successfully');
		} catch (error) {
			console.error('Error adding building:', error);
			toast.error('Error adding building');
		}
	};

	const handleUpdateBuilding = async (building: BuildingDTO) => {
		if (!net?.id || !building.id) return;
		try {
			const res = await buildingControllerApi.updateBuilding({ id: building.id, buildingDTO: building });
			const updatedBuildings = buildings.map((b) => (b.id === res.data.id ? res.data : b));
			setBuildings(updatedBuildings);
			toast.success('Building updated successfully');
		} catch (error) {
			console.error('Error updating building:', error);
			toast.error('Error updating building');
		}
	};

	const handleDeleteBuilding = async (buildingId: number) => {
		if (!net?.id) return;
		try {
			await buildingControllerApi.deleteBuilding({ id: buildingId });
			const filteredBuildings = buildings.filter((b) => b.id !== buildingId);
			setBuildings(filteredBuildings);
			toast.success('Building deleted successfully');
		} catch (error) {
			console.error('Error deleting building:', error);
			toast.error('Error deleting building');
		}
	};

	const handleAddTimedPlayback = async (timedPlayback: TimedPlaybackCreateDTO) => {
		if (!timedPlayback) return;
		try {
			const res = await timedPlaybackControllerApi.createTimedPlayback({
				timedPlaybackCreateDTO: { netId: Number(id), ...timedPlayback },
			});
			setTimedPlaybacks([...timedPlaybacks, res.data]);
			toast.success('Timed playback added successfully');
		} catch (error) {
			console.error('Error adding timed playback:', error);
			toast.error('Error adding timed playback');
		}
	};

	const handleUpdateTimedPlayback = async (timedPlayback: TimedPlaybackDTO) => {
		if (!timedPlayback.id) return;
		try {
			const res = await timedPlaybackControllerApi.updateTimedPlayback({
				id: timedPlayback.id,
				timedPlaybackDTO: timedPlayback,
			});
			const updatedTimedPlaybacks = timedPlaybacks.map((tp) => (tp.id === res.data.id ? res.data : tp));
			setTimedPlaybacks(updatedTimedPlaybacks);
			toast.success('Timed playback updated successfully');
		} catch (error) {
			console.error('Error updating timed playback:', error);
			toast.error('Error updating timed playback');
		}
	};

	const handleDeleteTimedPlayback = async (timedPlaybackId: number) => {
		if (!timedPlaybackId) return;
		try {
			await timedPlaybackControllerApi.deleteTimedPlayback({ id: timedPlaybackId });
			const filteredTimedPlaybacks = timedPlaybacks.filter((tp) => tp.id !== timedPlaybackId);
			setTimedPlaybacks(filteredTimedPlaybacks);
			toast.success('Timed playback deleted successfully');
		} catch (error) {
			console.error('Error deleting timed playback:', error);
			toast.error('Error deleting timed playback');
		}
	};

	const handleAddMember = async (userId: number) => {
		if (!net?.id || !userId) return;
		try {
			const res = await netControllerApi.addMemberToNet({ netId: net.id, userId });
			setMembers(res.data?.members ?? []);
			toast.success('Member added successfully');
		} catch (error) {
			console.error('Error adding member:', error);
			toast.error('Error adding member');
		}
	};

	const handleRemoveMember = async (userId: number) => {
		if (!net?.id || !userId) return;
		try {
			const res = await netControllerApi.removeMemberFromNet({ netId: net.id, userId });
			setMembers(res.data?.members ?? []);
			toast.success('Member removed successfully');
		} catch (error) {
			console.error('Error removing member:', error);
			toast.error('Error removing member');
		}
	};

	const handleAddCluster = async (cluster: ClusterCreateDTO) => {
		try {
			const res = await clusterControllerApi.createCluster({ clusterCreateDTO: cluster });
			setClusters([...clusters, res.data]);
			toast.success('Cluster added successfully');
		} catch (error) {
			console.error('Error adding cluster:', error);
			toast.error('Error adding cluster');
		}
	};

	const handleUpdateCluster = async (cluster: ClusterDTO) => {
		if (!cluster.id) return;
		try {
			const res = await clusterControllerApi.updateCluster({ id: cluster.id, clusterDTO: cluster });
			const updatedClusters = clusters.map((c) => (c.id === res.data.id ? res.data : c));
			setClusters(updatedClusters);
			toast.success('Cluster updated successfully');
		} catch (error) {
			console.error('Error updating cluster:', error);
			toast.error('Error updating cluster');
		}
	};

	const handleDeleteCluster = async (clusterId: number) => {
		try {
			await clusterControllerApi.deleteCluster({ id: clusterId });
			const filteredClusters = clusters.filter((c) => c.id !== clusterId);
			setClusters(filteredClusters);
			toast.success('Cluster deleted successfully');
		} catch (error) {
			console.error('Error deleting cluster:', error);
			toast.error('Error deleting cluster');
		}
	};

	const handleMergeClusters = async (sourceClusterId: number, targetClusterId: number, useSourcePlaylist?: boolean) => {
		if (!sourceClusterId || !targetClusterId) return;
		try {
			await clusterControllerApi.mergeClusters({
				sourceClusterId,
				targetClusterId,
				useSourcePlaylist,
			});
			const updatedClusters = clusters.filter((c) => c.id !== sourceClusterId);
			setClusters(updatedClusters);
			toast.success('Clusters merged successfully');
		} catch (err) {
			console.error('Error merging clusters:', err);
			toast.error('Error merging clusters');
		}
	};

	const handleSplitCluster = async (
		sourceClusterId: number,
		raspberryIds: Set<number>,
		clusterCreateDTO: ClusterCreateDTO,
		useSourcePlaylist?: boolean
	) => {
		if (!sourceClusterId || raspberryIds.size === 0) return;
		try {
			const res = await clusterControllerApi.splitCluster({
				sourceClusterId,
				raspberryIds,
				clusterCreateDTO,
				useSourcePlaylist,
			});
			setClusters((prev) => [...prev, res.data]);
			toast.success('Cluster split successfully');
		} catch (err) {
			console.error('Error splitting cluster:', err);
			toast.error('Error splitting cluster');
		}
	};

	if (loading) {
		return <div className="text-muted-foreground">Loading...</div>;
	}

	if (!net) {
		return <div className="text-red-500">Net not found.</div>;
	}

	return (
		<div className="space-y-6">
			<div className="flex items-center justify-between gap-2">
				<h2 className="flex flex-row items-center gap-2 text-2xl font-semibold">
					<NavLink to="/admin">
						<ArrowLeft className="h-6 w-6" />
					</NavLink>
					{net.name}
				</h2>
				<div className="flex flex-row items-center gap-2">
					{isSysAdmin() && (
						<Button
							onClick={() => setShowEditModal(true)}
							variant="outline"
						>
							<PenLine />
							Edit
						</Button>
					)}
					{/* <Button
						onClick={() => setShowDeleteModal(true)}
						variant="destructive"
					>
						<Trash2 />
						Delete
					</Button> */}
				</div>
			</div>

			<div className="grid grid-cols-1 gap-6 md:grid-cols-2">
				<Card>
					<CardHeader>
						<div className="flex items-center justify-between">
							<CardTitle className="text-lg">Default Playlist</CardTitle>
						</div>
					</CardHeader>
					<CardContent>
						<div className="mb-2 flex items-center space-x-2">
							{net.defaultPlaylist?.state && (
								<TooltipProvider>
									<Tooltip>
										<TooltipTrigger asChild>
											<span className={`h-3 w-3 rounded-sm ${stateColorMap[net.defaultPlaylist?.state]}`} />
										</TooltipTrigger>
										<TooltipContent>
											<p className="capitalize">{net.defaultPlaylist?.state.toLowerCase()}</p>
										</TooltipContent>
									</Tooltip>
								</TooltipProvider>
							)}
							<h3 className="text-xl font-medium">{net.defaultPlaylist?.name ?? 'No default playlist'}</h3>
						</div>
						<p className="mb-4 text-sm text-muted-foreground">{net.defaultPlaylist?.description ?? 'No description'}</p>
						<div className="flex items-center text-sm text-muted-foreground">
							<span>{net.defaultPlaylist?.songs?.length ?? 0} songs</span>
							<span className="mx-2">•</span>
							<span>{formatDuration(net.defaultPlaylist?.songs)}</span>
						</div>
					</CardContent>
				</Card>

				<Card>
					<CardHeader>
						<div className="flex items-center justify-between">
							<CardTitle className="text-lg">Current Playlist</CardTitle>
						</div>
					</CardHeader>
					<CardContent>
						{net.currentPlaylist ? (
							<>
								<div className="mb-2 flex items-center space-x-2">
									{net.currentPlaylist?.state && (
										<TooltipProvider>
											<Tooltip>
												<TooltipTrigger asChild>
													<span className={`h-3 w-3 rounded-sm ${stateColorMap[net.currentPlaylist?.state]}`} />
												</TooltipTrigger>
												<TooltipContent>
													<p className="capitalize">{net.currentPlaylist?.state.toLowerCase()}</p>
												</TooltipContent>
											</Tooltip>
										</TooltipProvider>
									)}
									<h3 className="text-xl font-medium">{net.currentPlaylist?.name}</h3>
								</div>
								<p className="mb-4 text-sm text-muted-foreground">{net.currentPlaylist?.description}</p>
								<div className="flex items-center text-sm text-muted-foreground">
									<span>{net.currentPlaylist?.songs?.length ?? 0} songs</span>
									<span className="mx-2">•</span>
									<span>{formatDuration(net.currentPlaylist?.songs)}</span>
								</div>
							</>
						) : (
							<p className="text-muted-foreground">No current playlist</p>
						)}
					</CardContent>
				</Card>
			</div>

			<Tabs
				defaultValue="buildings"
				className="h-fit w-full"
			>
				<TabsList className="mb-4 w-full max-md:h-fit max-md:overflow-scroll max-md:py-2">
					<TabsTrigger
						value="buildings"
						className="flex items-center gap-2 max-md:h-10 max-md:p-4"
					>
						<Building className="h-4 w-4" />
						Buildings
					</TabsTrigger>
					{isNetAdmin() && (
						<>
							<TabsTrigger
								value="clusters"
								className="flex items-center gap-2 max-md:h-10 max-md:p-4"
							>
								<Cpu className="h-4 w-4" />
								Clusters
							</TabsTrigger>
							<TabsTrigger
								value="timedPlaybacks"
								className="flex items-center gap-2 max-md:h-10 max-md:p-4"
							>
								<Clock className="h-4 w-4" />
								Timed Playbacks
							</TabsTrigger>
						</>
					)}

					<TabsTrigger
						value="members"
						className="flex items-center gap-2 max-md:h-10 max-md:p-4"
					>
						<Users className="h-4 w-4" />
						Members
					</TabsTrigger>
					{isNetAdmin() && (
						<>
							<TabsTrigger
								value="settings"
								className="flex items-center gap-2 max-md:h-10 max-md:p-4"
							>
								<Settings className="h-4 w-4" />
								Modes
							</TabsTrigger>
						</>
					)}
				</TabsList>

				<TabsContent
					value="buildings"
					className="space-y-4"
				>
					<BuildingsList
						buildings={buildings}
						netId={net.id!}
						onAddBuilding={handleAddBuilding}
						onUpdateBuilding={handleUpdateBuilding}
						onDeleteBuilding={handleDeleteBuilding}
					/>
				</TabsContent>

				{isNetAdmin() && (
					<>
						<TabsContent
							value="clusters"
							className="space-y-4"
						>
							<ClustersList
								clusters={clusters}
								netId={net.id!}
								onAddCluster={handleAddCluster}
								onUpdateCluster={handleUpdateCluster}
								onDeleteCluster={handleDeleteCluster}
								onMergeCluster={handleMergeClusters}
								onSplitCluster={handleSplitCluster}
							/>
						</TabsContent>

						<TabsContent
							value="timedPlaybacks"
							className="space-y-4"
						>
							<TimedPlaybacksList
								timedPlaybacks={timedPlaybacks}
								onAddTimedPlayback={handleAddTimedPlayback}
								onUpdateTimedPlayback={handleUpdateTimedPlayback}
								onDeleteTimedPlayback={handleDeleteTimedPlayback}
							/>
						</TabsContent>
					</>
				)}

				<TabsContent
					value="members"
					className="space-y-4"
				>
					<MembersSection
						members={members}
						onAddMember={handleAddMember}
						onRemoveMember={handleRemoveMember}
					/>
				</TabsContent>

				{isNetAdmin() && (
					<>
						<TabsContent value="settings">
							<ModeConfigPanel
								modeConfig={net.modeConfig ?? {}}
								netId={net.id!}
								onSave={(modeConfig: ModeConfigDTO) => void updateModeConfig(modeConfig)}
								isInNet={true}
								deferSave
							/>
						</TabsContent>
					</>
				)}
			</Tabs>

			{isSysAdmin() && (
				<NetUDDialog
					net={net}
					isOpen={showEditModal}
					onClose={() => setShowEditModal(false)}
					editAction={editAction}
				/>
			)}

			<NetDeleteDialog
				net={net}
				isOpen={showDeleteModal}
				onClose={() => setShowDeleteModal(false)}
				deleteAction={deleteAction}
				isLoading={loading}
			/>
		</div>
	);
}
