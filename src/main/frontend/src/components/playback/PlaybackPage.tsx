'use client';

import {
	Button,
	Card,
	CardContent,
	CardHeader,
	CardTitle,
	Dialog,
	DialogClose,
	DialogContent,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	Label,
	Select,
	SelectContent,
	SelectItem,
	SelectTrigger,
	SelectValue,
	Separator,
} from '@/components/ui';
import {
	ClusterControllerApi,
	NetControllerApi,
	PlaybackControllerApi,
	PlaylistControllerApi,
	PlaylistDTOStateEnum,
	type ClusterDTO,
	type NetDTO,
	type PlaylistDTO,
} from '@/generated-skeleton-api';
import { onSSEEvent, registerRefetchHandler } from '@/utilities';
import { Cpu, Network, PauseCircle, PenLine, PlayCircle, RefreshCcwDot, SkipForward } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';
import { ClusterDialog } from '../cluster/ClusterDialog';
import { ModeConfigSummary } from '../modeConfig/ModeConfigSummary';
import { NetDialog } from '../net';
import { PlaybackStatus } from './PlaybackStatus';

type TStartContext = {
	target: 'net' | 'cluster';
	id: number;
	defaultPlaylistId?: number;
};

export function PlaybackPage() {
	const playbackApi = useMemo(() => new PlaybackControllerApi(), []);
	const netApi = useMemo(() => new NetControllerApi(), []);
	const clusterApi = useMemo(() => new ClusterControllerApi(), []);
	const playlistApi = useMemo(() => new PlaylistControllerApi(), []);

	const [nets, setNets] = useState<NetDTO[]>([]);
	const [clusters, setClusters] = useState<ClusterDTO[]>([]);
	const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);
	const [loading, setLoading] = useState(false);

	const [showDialog, setShowDialog] = useState(false);
	const [context, setContext] = useState<TStartContext | null>(null);
	const [chosenPlaylistId, setChosenPlaylistId] = useState<number | undefined>(undefined);

	const [selectedCluster, setSelectedCluster] = useState<ClusterDTO | null>(null);
	const [selectedNet, setSelectedNet] = useState<NetDTO | null>(null);

	const loadAll = useCallback(async () => {
		setLoading(true);
		try {
			const netsRes = await netApi.getAllNets();
			const netsData = netsRes.data;
			setNets(netsData);

			const clusterPromises = netsData.map((net) => clusterApi.getClustersByNet({ netId: net.id! }));
			const clustersResults = await Promise.all(clusterPromises);
			const allClusters = clustersResults.flatMap((res) => res.data);
			setClusters(allClusters);
		} catch (e) {
			console.error('PlaybackPage load error', e);
			toast.error('Error loading nets and clusters');
		} finally {
			setLoading(false);
		}
	}, [netApi, clusterApi]);

	const fetchPlaylists = useCallback(async () => {
		try {
			const res = await playlistApi.getAllPlaylists();
			const nonDraftPlaylists = res.data.filter((pl) => pl.state !== PlaylistDTOStateEnum.DRAFT);
			setPlaylists(nonDraftPlaylists);
		} catch (e) {
			console.error('Error fetching playlists', e);
			toast.error('Error fetching playlists');
		}
	}, [playlistApi]);

	useEffect(() => {
		void loadAll();
		void fetchPlaylists();
	}, [loadAll, fetchPlaylists]);

	useEffect(() => {
		const unregister = onSSEEvent('playback', (playback) => {
			console.debug('[SSE] Playback event received', playback);
			void loadAll();
		});

		return unregister;
	}, [loadAll]);

	useEffect(() => {
		const unregisterNet = registerRefetchHandler('NET', () => {
			console.debug('[SSE] NET update – refetching nets');
			void loadAll();
		});

		const unregisterCluster = registerRefetchHandler('CLUSTER', () => {
			console.debug('[SSE] CLUSTER update – refetching clusters');
			void loadAll();
		});

		const unregisterPlaylist = registerRefetchHandler('PLAYLIST', () => {
			console.debug('[SSE] PLAYLIST update – refetching playlists');
			void playlistApi
				.getAllPlaylists()
				.then((r) => setPlaylists(r.data))
				.catch((e) => {
					console.error('SSE: Failed to reload playlists', e);
					toast.error('Error reloading playlists');
				});
		});

		return () => {
			unregisterNet();
			unregisterCluster();
			unregisterPlaylist();
		};
	}, [loadAll, playlistApi]);

	if (loading) {
		return <p className="py-8 text-center text-muted-foreground">Loading…</p>;
	}

	const openDialog = (target: 'net' | 'cluster', id: number, defaultPlaylistId?: number) => {
		setContext({ target, id, defaultPlaylistId });
		setChosenPlaylistId(defaultPlaylistId);
		setShowDialog(true);
	};

	const handleStart = async () => {
		if (!context || chosenPlaylistId == null) return;
		const { target, id } = context;
		try {
			setLoading(true);
			if (target === 'net') {
				await playbackApi.startNetPlayback({ id, playlistId: chosenPlaylistId });
			} else {
				await playbackApi.startClusterPlayback({ id, playlistId: chosenPlaylistId });
			}
			await loadAll();
		} catch (e) {
			console.error('Error starting playback', e);
			toast.error('Error starting playback');
		} finally {
			setShowDialog(false);
			setLoading(false);
			toast.success('Playback started successfully');
		}
	};

	const handleStop = async (target: 'net' | 'cluster', id: number, restartPlaylistId?: number) => {
		if (restartPlaylistId) {
			// TODO: remove when resume endpoint is created on BE
			try {
				if (target === 'net') {
					await playbackApi.startNetPlayback({ id, playlistId: restartPlaylistId });
				} else {
					await playbackApi.startClusterPlayback({ id, playlistId: restartPlaylistId });
				}
				await loadAll();
			} catch (e) {
				console.error(e);
				toast.error('Error resuming playback');
			}
			return;
		} else {
			try {
				if (target === 'net') {
					await playbackApi.stopNetPlayback({ id });
				} else {
					await playbackApi.stopClusterPlayback({ id });
				}
				await loadAll();
			} catch (e) {
				console.error(e);
				toast.error('Error stopping playback');
			}
		}
	};

	const handleSkip = async (target: 'net' | 'cluster', id: number) => {
		try {
			if (target === 'net') {
				await playbackApi.skipNetPlayback({ id });
			} else {
				await playbackApi.skipClusterPlayback({ id });
			}
			await loadAll();
		} catch (e) {
			console.error(e);
			toast.error('Error skipping track');
		}
	};

	const handleUpdateNet = async (updated: NetDTO) => {
		if (!updated.id) return;
		try {
			await netApi.updateNet({
				id: updated.id,
				netDTO: updated,
			});
			toast.success('Net updated');
			await loadAll();
			setSelectedNet(null);
		} catch (error) {
			console.error('Error updating net:', error);
			toast.error('Failed to update net');
		}
	};

	return (
		<>
			<div className="space-y-6">
				{nets.map((net) => {
					const itsClusters = clusters.filter((c) => c.netId === net.id);
					const isPlayingNet = !!net.currentPlaylist?.id;

					return (
						<Card key={net.id}>
							<CardHeader className="flex flex-col pb-2 sm:flex-row sm:items-center sm:justify-between">
								<div className="flex w-full items-center justify-between gap-2">
									<div className="flex items-center gap-2">
										<Network className="h-6 w-6" />
										<CardTitle>{net.name}</CardTitle>
									</div>
									<Button
										variant="ghost"
										size="sm"
										onClick={() => setSelectedNet(net)}
									>
										<PenLine />
										Edit
									</Button>
								</div>
							</CardHeader>

							<CardContent className="space-y-4">
								<div className="flex flex-row justify-around gap-3 max-sm:flex-col max-sm:justify-start">
									<div>
										<div className="text-sm font-medium">Default Playlist</div>
										<div className="text-muted-foreground">{net.defaultPlaylist?.name ?? '—'}</div>
									</div>

									<div className="">
										<div className="text-sm font-medium">Now Playing</div>
										<div className="text-lg">{net.currentPlaylist?.name ?? 'Nothing'}</div>
										{net.currentPlaylist?.songs &&
											net.currentSongId &&
											(() => {
												const currentSong = net.currentPlaylist.songs.find((s) => s.id === net.currentSongId);
												if (!currentSong) return null;
												return (
													<PlaybackStatus
														song={currentSong}
														startTimeStamp={net.startTimeStamp}
														stopTimeStamp={net.stopTimeStamp}
														isPlaying={net.isPlaying}
													/>
												);
											})()}
									</div>

									<div>
										<div className="text-sm font-medium">Modes</div>
										<ModeConfigSummary modeConfig={net.modeConfig} />
									</div>
								</div>

								<div className="mt-4 flex w-full justify-between gap-2 sm:mt-0">
									{isPlayingNet && (
										<Button
											className={isPlayingNet ? '' : 'flex-1'}
											variant="outline"
											onClick={() => openDialog('net', net.id!, net.defaultPlaylist?.id)}
										>
											<PlayCircle className="min-h-5 min-w-5" />
										</Button>
									)}
									<Button
										className={isPlayingNet ? 'flex-1' : ''}
										variant="outline"
										disabled={!isPlayingNet}
										onClick={() => void handleStop('net', net.id!, net.isPlaying ? undefined : net.currentPlaylist?.id)}
									>
										{net.isPlaying ? (
											<PauseCircle className="min-h-5 min-w-5" />
										) : (
											<RefreshCcwDot className="min-h-5 min-w-5" />
										)}
										{!isPlayingNet ? '' : net.isPlaying ? 'Stop' : 'Restart'}
									</Button>
									{!isPlayingNet && (
										<Button
											className={isPlayingNet ? '' : 'flex-1'}
											variant="outline"
											onClick={() => openDialog('net', net.id!, net.defaultPlaylist?.id)}
										>
											<PlayCircle className="min-h-5 min-w-5" /> Start
										</Button>
									)}
									<Button
										variant="outline"
										disabled={!isPlayingNet || !net.isPlaying}
										onClick={() => void handleSkip('net', net.id!)}
									>
										<SkipForward className="min-h-5 min-w-5" />
									</Button>
								</div>

								{itsClusters.length > 0 && (
									<>
										<Separator />
										{itsClusters.map((cluster) => {
											const isPlayingCluster = !!cluster.currentPlaylist?.id;
											return (
												<Card
													key={cluster.id}
													className="mt-4"
												>
													<CardHeader className="flex flex-col pb-2 sm:flex-row sm:items-center sm:justify-between">
														<div className="flex w-full items-center justify-between gap-2">
															<div className="flex items-center gap-2">
																<Cpu className="h-5 w-5" />
																<CardTitle className="text-base">{cluster.name}</CardTitle>
															</div>
															<Button
																variant="ghost"
																size="sm"
																onClick={() => setSelectedCluster(cluster)}
															>
																<PenLine />
																Edit
															</Button>
														</div>
													</CardHeader>
													<CardContent className="space-y-2">
														<div className="flex flex-row justify-around gap-3 max-sm:flex-col max-sm:justify-start">
															<div>
																<div className="text-sm font-medium">Default Playlist</div>
																<div className="text-muted-foreground">{cluster.defaultPlaylist?.name ?? '—'}</div>
															</div>

															<div className="">
																<div className="text-sm font-medium">Now Playing</div>
																<div className="text-lg">{cluster.currentPlaylist?.name ?? 'Nothing'}</div>
																{cluster.currentPlaylist?.songs &&
																	cluster.currentSongId &&
																	(() => {
																		const currentSong = cluster.currentPlaylist.songs.find(
																			(s) => s.id === cluster.currentSongId
																		);
																		if (!currentSong) return null;
																		return (
																			<PlaybackStatus
																				song={currentSong}
																				startTimeStamp={cluster.startTimeStamp}
																				stopTimeStamp={cluster.stopTimeStamp}
																				isPlaying={cluster.isPlaying}
																			/>
																		);
																	})()}
															</div>

															<div>
																<div className="text-sm font-medium">Modes</div>
																<ModeConfigSummary modeConfig={cluster.modeConfig} />
															</div>
														</div>

														<div className="mt-4 flex w-full justify-between gap-2 sm:mt-0">
															{isPlayingCluster && (
																<Button
																	className={isPlayingCluster ? '' : 'flex-1'}
																	variant="outline"
																	onClick={() => openDialog('cluster', cluster.id!, cluster.defaultPlaylist?.id)}
																>
																	<PlayCircle className="min-h-5 min-w-5" />
																</Button>
															)}
															<Button
																className={isPlayingCluster ? 'flex-1' : ''}
																variant="outline"
																disabled={!isPlayingCluster}
																onClick={() =>
																	void handleStop(
																		'cluster',
																		cluster.id!,
																		cluster.isPlaying ? undefined : cluster.currentPlaylist?.id
																	)
																}
															>
																{cluster.isPlaying ? (
																	<PauseCircle className="min-h-5 min-w-5" />
																) : (
																	<RefreshCcwDot className="min-h-5 min-w-5" />
																)}
																{!isPlayingCluster ? '' : cluster.isPlaying ? 'Stop' : 'Restart'}
															</Button>
															{!isPlayingCluster && (
																<Button
																	className={isPlayingCluster ? '' : 'flex-1'}
																	variant="outline"
																	onClick={() => openDialog('cluster', cluster.id!, cluster.currentPlaylist?.id)}
																>
																	<PlayCircle className="min-h-5 min-w-5" /> Start
																</Button>
															)}
															<Button
																variant="outline"
																disabled={!isPlayingCluster || !cluster.isPlaying}
																onClick={() => void handleSkip('cluster', cluster.id!)}
															>
																<SkipForward className="min-h-5 min-w-5" />
															</Button>
														</div>
													</CardContent>
												</Card>
											);
										})}
									</>
								)}
							</CardContent>
						</Card>
					);
				})}
			</div>

			<ClusterDialog
				isOpen={!!selectedCluster}
				cluster={selectedCluster}
				netId={selectedCluster?.netId ?? 0}
				isNew={false}
				onClose={() => setSelectedCluster(null)}
				onSubmit={async (updated: ClusterDTO) => {
					if (!updated.id) return;
					await clusterApi.updateCluster({
						id: updated.id,
						clusterDTO: updated,
					});
					toast.success('Cluster updated');
					await loadAll();
					setSelectedCluster(null);
				}}
			/>

			<NetDialog
				isOpen={!!selectedNet}
				net={selectedNet ?? undefined}
				onClose={() => setSelectedNet(null)}
				editAction={handleUpdateNet}
				isLoading={loading}
			/>

			<Dialog
				open={showDialog}
				onOpenChange={(o) => !o && setShowDialog(false)}
			>
				<DialogContent className="sm:max-w-md">
					<DialogHeader>
						<DialogTitle>Select Playlist</DialogTitle>
					</DialogHeader>

					<div className="space-y-1">
						<Label htmlFor="playlist-select">Playlist</Label>
						<Select
							value={chosenPlaylistId != null ? String(chosenPlaylistId) : ''}
							onValueChange={(val) => setChosenPlaylistId(val === '' ? undefined : Number(val))}
						>
							<SelectTrigger
								id="playlist-select"
								className="w-full"
							>
								<SelectValue placeholder="Choose a playlist" />
							</SelectTrigger>
							<SelectContent>
								{playlists.map((pl) => (
									<SelectItem
										key={pl.id}
										value={String(pl.id!)}
									>
										{pl.name}
									</SelectItem>
								))}
							</SelectContent>
						</Select>
					</div>

					<DialogFooter>
						<DialogClose asChild>
							<Button variant="outline">Cancel</Button>
						</DialogClose>
						<Button
							onClick={() => void handleStart()}
							disabled={chosenPlaylistId == null}
						>
							Play
						</Button>
					</DialogFooter>
				</DialogContent>
			</Dialog>
		</>
	);
}
