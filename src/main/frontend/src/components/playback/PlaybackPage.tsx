'use client';

import {
	Button,
	Card,
	CardContent,
	CardHeader,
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
	type ClusterDTO,
	type NetDTO,
	type PlaylistDTO,
} from '@/generated-skeleton-api';
import { Cpu, Network, Pause, Play, SkipForward } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';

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
	const [loading, setLoading] = useState(true);

	const [showDialog, setShowDialog] = useState(false);
	const [context, setContext] = useState<TStartContext | null>(null);
	const [chosenPlaylistId, setChosenPlaylistId] = useState<number | undefined>(undefined);

	const loadAll = useCallback(async () => {
		setLoading(true);
		try {
			const netRes = await netApi.getAllNets();
			setNets(netRes.data);
			const clRes = await clusterApi.getAllClusters();
			setClusters(clRes.data);
		} catch (e) {
			console.error('PlaybackPage load error', e);
		} finally {
			setLoading(false);
		}
	}, [netApi, clusterApi]);

	useEffect(() => {
		void loadAll();
	}, [loadAll]);

	useEffect(() => {
		void playlistApi
			.getAllPlaylists()
			.then((r) => setPlaylists(r.data))
			.catch((e) => console.error('Error loading playlists', e));
	}, [playlistApi]);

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
			if (target === 'net') {
				await playbackApi.startNetPlayback({ id, playlistId: chosenPlaylistId });
			} else {
				await playbackApi.startClusterPlayback({ id, playlistId: chosenPlaylistId });
			}
			await loadAll();
		} catch (e) {
			console.error('Error starting playback', e);
		} finally {
			setShowDialog(false);
		}
	};

	const handleStopNet = async (id: number) => {
		try {
			await playbackApi.stopNetPlayback({ id });
			await loadAll();
		} catch (e) {
			console.error(e);
		}
	};
	const handleSkipNet = async (id: number) => {
		try {
			await playbackApi.skipNetPlayback({ id });
			await loadAll();
		} catch (e) {
			console.error(e);
		}
	};
	const handleStopCluster = async (id: number) => {
		try {
			await playbackApi.stopClusterPlayback({ id });
			await loadAll();
		} catch (e) {
			console.error(e);
		}
	};
	const handleSkipCluster = async (id: number) => {
		try {
			await playbackApi.skipClusterPlayback({ id });
			await loadAll();
		} catch (e) {
			console.error(e);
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
							<CardHeader className="flex flex-col sm:flex-row sm:items-center sm:justify-between">
								<div>
									<div className="flex items-center gap-2">
										<Network className="h-6 w-6" />
										<h3 className="text-lg font-semibold">{net.name}</h3>
									</div>
									<div className="mt-1 text-sm text-muted-foreground">
										Now playing: {net.currentPlaylist?.name ?? 'Nothing'}
									</div>
								</div>

								<div className="mt-3 flex gap-2 sm:mt-0">
									<Button
										size="sm"
										onClick={() => openDialog('net', net.id!, net.defaultPlaylist?.id)}
									>
										<Play className="mr-1 h-4 w-4" /> Start
									</Button>
									<Button
										size="sm"
										disabled={!isPlayingNet}
										onClick={() => void handleStopNet(net.id!)}
									>
										<Pause className="mr-1 h-4 w-4" /> Stop
									</Button>
									<Button
										size="sm"
										disabled={!isPlayingNet}
										onClick={() => void handleSkipNet(net.id!)}
									>
										<SkipForward className="mr-1 h-4 w-4" /> Skip
									</Button>
								</div>
							</CardHeader>

							{itsClusters.length > 0 && (
								<>
									<Separator />
									<CardContent className="space-y-4">
										{itsClusters.map((cluster) => {
											const isPlayingCluster = !!cluster.currentPlaylist?.id;
											return (
												<div
													key={cluster.id}
													className="flex flex-col sm:flex-row sm:items-center sm:justify-between"
												>
													<div className="flex items-center gap-2">
														<Cpu className="h-5 w-5" />
														<span className="font-medium">{cluster.name}</span>
													</div>
													<div className="mt-1 text-sm text-muted-foreground sm:mt-0">
														Now playing: {cluster.currentPlaylist?.name ?? 'Nothing'}
													</div>
													<div className="mt-3 flex gap-2 sm:mt-0">
														<Button
															size="sm"
															onClick={() => openDialog('cluster', cluster.id!, cluster.defaultPlaylist?.id)}
														>
															<Play className="mr-1 h-4 w-4" /> Start
														</Button>
														<Button
															size="sm"
															disabled={!isPlayingCluster}
															onClick={() => void handleStopCluster(cluster.id!)}
														>
															<Pause className="mr-1 h-4 w-4" /> Stop
														</Button>
														<Button
															size="sm"
															disabled={!isPlayingCluster}
															onClick={() => void handleSkipCluster(cluster.id!)}
														>
															<SkipForward className="mr-1 h-4 w-4" /> Skip
														</Button>
													</div>
												</div>
											);
										})}
									</CardContent>
								</>
							)}
						</Card>
					);
				})}
			</div>

			<Dialog
				open={showDialog}
				onOpenChange={(o) => !o && setShowDialog(false)}
			>
				<DialogContent>
					<DialogHeader>
						<DialogTitle>Select Playlist</DialogTitle>
					</DialogHeader>

					<div className="space-y-4">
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
							<Button
								variant="outline"
								type="button"
							>
								Cancel
							</Button>
						</DialogClose>
						<Button
							type="button"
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
