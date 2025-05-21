'use client';

import {
	Input,
	Label,
	Select,
	SelectContent,
	SelectItem,
	SelectTrigger,
	SelectValue,
	Separator,
} from '@/components/ui';
import type { ClusterDTO, ModeConfigDTO, NetDTO, PlaylistDTO } from '@/generated-skeleton-api';
import { parseLocalTime } from '@/lib';
import type React from 'react';
import { useState } from 'react';
import { ModeConfigPanel } from '../modeConfig/ModeConfigPanel';

type TClusterFormProps = {
	cluster: ClusterDTO;
	netId: number;
	onSubmit: (cluster: ClusterDTO) => Promise<void>;
	isLoading?: boolean;
};

export function ClusterForm({ cluster, netId, onSubmit, isLoading = false }: TClusterFormProps) {
	// Mock playlists for the select
	const playlists: PlaylistDTO[] = [
		{ id: 1, name: 'Morning Playlist', description: 'Energetic morning music' },
		{ id: 2, name: 'Afternoon Playlist', description: 'Relaxing afternoon tunes' },
		{ id: 3, name: 'Evening Playlist', description: 'Calm evening melodies' },
	];

	const [formData, setFormData] = useState<ClusterDTO>({
		id: cluster?.id,
		name: cluster?.name ?? '',
		net: { id: netId } as NetDTO,
		defaultPlaylist: cluster?.defaultPlaylist,
		currentPlaylist: cluster?.currentPlaylist,
		raspberryIds: cluster?.raspberryIds ?? new Set(),
		modeConfig: cluster?.modeConfig ?? {
			eco: false,
			timeout: 30,
			nightMode: false,
			nightStartTime: parseLocalTime('00:00'),
			nightEndTime: parseLocalTime('00:00'),
		},
	});

	const handleSubmit = async (e: React.FormEvent) => {
		e.preventDefault();
		await onSubmit(formData);
	};

	const updateModeConfig = (modeConfig: ModeConfigDTO) => {
		setFormData({
			...formData,
			modeConfig,
		});
	};

	if (isLoading) {
		return <div className="text-center">Loading...</div>;
	}

	return (
		<form
			id="cluster-form"
			onSubmit={void handleSubmit}
			className="space-y-6"
		>
			<div className="space-y-2">
				<Label htmlFor="name">Name</Label>
				<Input
					id="name"
					placeholder="Enter cluster name"
					value={formData.name}
					onChange={(e) => setFormData({ ...formData, name: e.target.value })}
					required
				/>
			</div>

			<Separator />

			<div className="space-y-4">
				<h3 className="text-lg font-medium">Playlists</h3>

				<div className="space-y-2">
					<Label htmlFor="default-playlist">Default Playlist</Label>
					<Select
						value={formData.defaultPlaylist?.id?.toString()}
						onValueChange={(value) => {
							const playlist = playlists.find((p) => p.id === Number.parseInt(value));
							setFormData({ ...formData, defaultPlaylist: playlist });
						}}
					>
						<SelectTrigger id="default-playlist">
							<SelectValue placeholder="Select a default playlist" />
						</SelectTrigger>
						<SelectContent>
							{playlists.map((playlist) => (
								<SelectItem
									key={playlist.id}
									value={playlist.id!.toString()}
								>
									{playlist.name}
								</SelectItem>
							))}
						</SelectContent>
					</Select>
				</div>

				<div className="space-y-2">
					<Label htmlFor="current-playlist">Current Playlist</Label>
					<Select
						value={formData.currentPlaylist?.id?.toString()}
						onValueChange={(value) => {
							const playlist = playlists.find((p) => p.id === Number.parseInt(value));
							setFormData({ ...formData, currentPlaylist: playlist });
						}}
					>
						<SelectTrigger id="current-playlist">
							<SelectValue placeholder="Select a current playlist" />
						</SelectTrigger>
						<SelectContent>
							{playlists.map((playlist) => (
								<SelectItem
									key={playlist.id}
									value={playlist.id!.toString()}
								>
									{playlist.name}
								</SelectItem>
							))}
						</SelectContent>
					</Select>
				</div>
			</div>

			<Separator />

			<ModeConfigPanel
				modeConfig={formData.modeConfig ?? {}}
				onSave={updateModeConfig}
			/>
		</form>
	);
}
