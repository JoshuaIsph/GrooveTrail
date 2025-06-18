'use client';

import {
	ClusterControllerApi,
	NetControllerApi,
	PlaybackControllerApi,
	PlaylistControllerApi,
	PlaylistCreateDTO,
	PlaylistDTO,
	PlaylistDTOStateEnum,
	type ClusterDTO,
	type NetDTO,
} from '@/generated-skeleton-api';
import Fuse from 'fuse.js';
import { Plus } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';
import { Button, Input, Label, Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '../ui';
import { NetClusterSelectionDialog, TSelection } from './NetClusterSelectionDialog';
import { PlaylistCard } from './PlaylistCard';
import PlaylistDeleteDialog from './PlaylistDeleteDialog';
import { PlaylistDialog } from './PlaylistDialog'; // <-- unified dialog import

type TPlaylistGridProps = {
	playlists: PlaylistDTO[];
	playlistControllerApi: PlaylistControllerApi;
	setPlaylists: (playlists: PlaylistDTO[]) => void;
};

export function PlaylistGrid({ playlists, playlistControllerApi, setPlaylists }: TPlaylistGridProps) {
	const playbackApi = useMemo(() => new PlaybackControllerApi(), []);
	const netApi = useMemo(() => new NetControllerApi(), []);
	const clusterApi = useMemo(() => new ClusterControllerApi(), []);

	const [nets, setNets] = useState<NetDTO[]>([]);
	const [clusters, setClusters] = useState<ClusterDTO[]>([]);

	const [selectedPlaylist, setSelectedPlaylist] = useState<PlaylistDTO | null>(null);
	const [showSelectDialog, setShowSelectDialog] = useState(false);
	const [showEditDialog, setShowEditDialog] = useState(false);
	const [showDeleteDialog, setShowDeleteDialog] = useState(false);
	const [showCreateDialog, setShowCreateDialog] = useState(false);
	const [loading, setLoading] = useState(false);

	const [searchTerm, setSearchTerm] = useState('');
	const [statusFilter, setStatusFilter] = useState<PlaylistDTOStateEnum | 'all'>('all');
	const [sortKey, setSortKey] = useState<'created' | 'duration'>('created');

	useEffect(() => {
		async function loadAll() {
			try {
				const netsRes = await netApi.getAllNets();
				setNets(netsRes.data);
				const clustersRes = await clusterApi.getAllClusters();
				setClusters(clustersRes.data);
			} catch (e) {
				console.error('Error loading nets/clusters', e);
				toast.error('Error loading nets and clusters');
			}
		}
		void loadAll();
	}, [netApi, clusterApi]);

	const filteredPlaylists = useMemo(() => {
		let result = playlists;

		if (searchTerm.trim()) {
			const fuse = new Fuse(playlists, {
				keys: ['name', 'description'],
				threshold: 0.4,
			});
			result = fuse.search(searchTerm).map((res) => res.item);
		}

		if (statusFilter !== 'all') {
			result = result.filter((pl) => pl.state === statusFilter);
		}

		result = result.sort((a, b) => {
			if (sortKey === 'created') {
				return (b.id ?? 0) - (a.id ?? 0);
			} else {
				const durationA = a.songs?.reduce((sum, s) => sum + (s.duration ?? 0), 0) ?? 0;
				const durationB = b.songs?.reduce((sum, s) => sum + (s.duration ?? 0), 0) ?? 0;
				return durationB - durationA;
			}
		});

		return result;
	}, [playlists, searchTerm, statusFilter, sortKey]);

	const handleCloseAll = () => {
		setSelectedPlaylist(null);
		setShowSelectDialog(false);
		setShowEditDialog(false);
		setShowDeleteDialog(false);
		setShowCreateDialog(false);
		setLoading(false);
	};

	const handlePlayClick = (pl: PlaylistDTO) => {
		setSelectedPlaylist(pl);
		setShowSelectDialog(true);
	};

	const handleEditClick = (pl: PlaylistDTO) => {
		setSelectedPlaylist(pl);
		setShowEditDialog(true);
	};

	const handleDeleteClick = (pl: PlaylistDTO) => {
		setSelectedPlaylist(pl);
		setShowDeleteDialog(true);
	};

	const handleStart = async (sel: TSelection) => {
		if (!selectedPlaylist?.id) return;
		const { type, id } = sel;
		try {
			setLoading(true);
			if (type === 'net') {
				await playbackApi.startNetPlayback({ id, playlistId: selectedPlaylist.id });
			} else {
				await playbackApi.startClusterPlayback({ id, playlistId: selectedPlaylist.id });
			}
			toast.success(`Playback started on ${type} with ID ${id}`);
		} catch (e) {
			console.error('Error starting playback', e);
			toast.error('Error starting playback');
		} finally {
			handleCloseAll();
		}
	};

	const editAction = async (updated: PlaylistDTO) => {
		if (!updated.id) return;
		try {
			setLoading(true);
			const res = await playlistControllerApi.updatePlaylist({
				id: updated.id,
				playlistDTO: {
					...updated,
					songs: undefined, // songs updated separately
				},
			});

			await playlistControllerApi.updatePlaylistSongs({
				id: updated.id,
				songIdListDTO: {
					songIds: updated.songs?.map((s) => s.id!) ?? [],
				},
			});

			const updatedPlaylists = playlists.map((p) => (p.id === updated.id ? { ...res.data, songs: updated.songs } : p));
			setPlaylists(updatedPlaylists);
		} catch (e) {
			console.error('Error editing playlist', e);
			toast.error('Failed to save changes');
		} finally {
			handleCloseAll();
		}
	};

	const createAction = async (dto: PlaylistCreateDTO, songIds: number[]) => {
		try {
			setLoading(true);
			const createRes = await playlistControllerApi.createPlaylist({ playlistCreateDTO: dto });
			const playlist = createRes.data;

			const songsRes = await playlistControllerApi.updatePlaylistSongs({
				id: playlist.id!,
				songIdListDTO: { songIds },
			});

			setPlaylists([...playlists, { ...playlist, songs: songsRes.data.songs }]);
		} catch (e) {
			console.error('Error creating playlist', e);
			toast.error('Failed to create playlist');
		} finally {
			handleCloseAll();
		}
	};

	const deleteAction = async () => {
		if (!selectedPlaylist?.id) return;
		try {
			setLoading(true);
			await playlistControllerApi.deletePlaylist({ id: selectedPlaylist.id });
			const updatedPlaylists = playlists.filter((p) => p.id !== selectedPlaylist.id);
			setPlaylists(updatedPlaylists);
			toast.success('Playlist deleted successfully');
		} catch (e) {
			console.error('Error deleting playlist', e);
			toast.error('Error deleting playlist');
		} finally {
			handleCloseAll();
		}
	};

	if (!playlists.length) {
		return (
			<div className="flex h-full items-center justify-center">
				<p className="text-muted-foreground">No playlists available.</p>
			</div>
		);
	}

	return (
		<>
			<div className="mb-6 space-y-4">
				<div className="flex flex-nowrap gap-4 max-md:flex-wrap">
					<div className="flex w-full flex-col gap-1">
						<Label>Search</Label>
						<Input
							value={searchTerm}
							onChange={(e) => setSearchTerm(e.target.value)}
							placeholder="Search playlists"
						/>
					</div>

					<div className="flex flex-col gap-1 max-md:flex-1">
						<Label>Status</Label>
						<Select
							value={statusFilter}
							onValueChange={(val) => setStatusFilter(val as typeof statusFilter)}
						>
							<SelectTrigger className="w-full">
								<SelectValue placeholder="All" />
							</SelectTrigger>
							<SelectContent>
								<SelectItem value="all">All</SelectItem>
								{Object.values(PlaylistDTOStateEnum).map((status) => (
									<SelectItem
										key={status}
										value={status}
									>
										<span className="capitalize">{status.toLowerCase()}</span>
									</SelectItem>
								))}
							</SelectContent>
						</Select>
					</div>

					<div className="flex flex-col gap-1 max-md:flex-1">
						<Label>Sort By</Label>
						<Select
							value={sortKey}
							onValueChange={(val) => setSortKey(val as typeof sortKey)}
						>
							<SelectTrigger className="w-full">
								<SelectValue placeholder="Sort" />
							</SelectTrigger>
							<SelectContent>
								<SelectItem value="created">Creation Date</SelectItem>
								<SelectItem value="duration">Total Song Time</SelectItem>
							</SelectContent>
						</Select>
					</div>
				</div>

				<div className="flex justify-start">
					<Button onClick={() => setShowCreateDialog(true)}>
						<Plus /> Add Playlist
					</Button>
				</div>
			</div>

			{filteredPlaylists.length === 0 ? (
				<div className="flex h-full items-center justify-center">
					<p className="text-muted-foreground">No playlists match your filters.</p>
				</div>
			) : (
				<div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
					{filteredPlaylists.map((pl) => (
						<PlaylistCard
							key={pl.id}
							playlist={pl}
							onPlay={handlePlayClick}
							onEdit={handleEditClick}
							onDelete={handleDeleteClick}
						/>
					))}
				</div>
			)}

			{selectedPlaylist && (
				<>
					<NetClusterSelectionDialog
						isOpen={showSelectDialog}
						onClose={handleCloseAll}
						playlist={selectedPlaylist}
						nets={nets}
						clusters={clusters}
						onSelect={(sel) => void handleStart(sel)}
						isLoading={loading}
					/>

					<PlaylistDialog
						isOpen={showEditDialog}
						onClose={handleCloseAll}
						playlist={selectedPlaylist}
						editAction={editAction}
						isLoading={loading}
					/>

					<PlaylistDeleteDialog
						playlist={selectedPlaylist}
						isOpen={showDeleteDialog}
						deleteAction={deleteAction}
						onClose={handleCloseAll}
						isLoading={loading}
					/>
				</>
			)}

			{showCreateDialog && (
				<PlaylistDialog
					isOpen={showCreateDialog}
					onClose={handleCloseAll}
					createAction={createAction}
					isLoading={loading}
				/>
			)}
		</>
	);
}
