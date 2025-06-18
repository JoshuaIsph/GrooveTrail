import { ModeConfigDTO } from '@/generated-skeleton-api';
import { PauseCircle, PlayCircle, SkipForward } from 'lucide-react';
import { ModeConfigSummary } from '../modeConfig/ModeConfigSummary';
import { Button, Card, CardContent, CardHeader, CardTitle } from '../ui';

export const PlaylistInfo = ({ title, value }: { title: string; value: string }) => (
	<div className="flex flex-col">
		<div className="text-sm font-medium">{title}</div>
		<div className={`text-${title === 'Now Playing' ? 'lg' : 'muted-foreground'}`}>
			{value || (title === 'Now Playing' ? 'Nothing' : '—')}
		</div>
	</div>
);

export const PlaybackControls = ({
	type,
	id,
	defaultPlaylistId,
	currentPlaylistId,
	isPlaying,
	isAvailable,
	openDialog,
	handleStop,
	handleSkip,
}: {
	type: 'net' | 'cluster';
	id: number;
	defaultPlaylistId?: number;
	currentPlaylistId?: number;
	isPlaying?: boolean;
	isAvailable: boolean;
	openDialog: (type: string, id: number, playlistId?: number) => void;
	handleStop: (type: string, id: number, current?: number) => void;
	handleSkip: (type: string, id: number) => void;
}) => {
	return (
		<div className="flex w-full flex-wrap justify-between gap-2">
			{isAvailable && (
				<Button
					variant="outline"
					onClick={() => openDialog(type, id, defaultPlaylistId)}
				>
					<PlayCircle className="min-h-5 min-w-5" />
				</Button>
			)}
			<Button
				variant="outline"
				disabled={!isAvailable}
				className="flex-1"
				onClick={() => handleStop(type, id, isPlaying ? undefined : currentPlaylistId)}
			>
				<PauseCircle className="min-h-5 min-w-5" />
				{isAvailable ? (isPlaying ? 'Stop' : 'Resume') : ''}
			</Button>
			{!isAvailable && (
				<Button
					variant="outline"
					className="flex-1"
					onClick={() => openDialog(type, id, defaultPlaylistId)}
				>
					<PlayCircle className="min-h-5 min-w-5" />
					Start
				</Button>
			)}
			<Button
				variant="outline"
				disabled={!isAvailable || !isPlaying}
				onClick={() => handleSkip(type, id)}
			>
				<SkipForward className="min-h-5 min-w-5" />
			</Button>
		</div>
	);
};

export const EntityCard = ({
	icon,
	title,
	defaultPlaylist,
	currentPlaylist,
	modeConfig,
	onEdit,
	children,
}: {
	icon: React.ReactNode;
	title: string;
	defaultPlaylist?: string;
	currentPlaylist?: string;
	modeConfig?: ModeConfigDTO;
	onEdit: () => void;
	children?: React.ReactNode;
}) => (
	<Card>
		<CardHeader className="flex flex-col pb-2 sm:flex-row sm:items-center sm:justify-between">
			<div className="flex items-center gap-2">
				{icon}
				<CardTitle>{title}</CardTitle>
			</div>
		</CardHeader>
		<CardContent className="space-y-4">
			<div className="flex flex-wrap justify-around gap-4 max-sm:flex-col sm:gap-8">
				<PlaylistInfo
					title="Default Playlist"
					value={defaultPlaylist ?? ''}
				/>
				<PlaylistInfo
					title="Now Playing"
					value={currentPlaylist ?? ''}
				/>
			</div>
			<div className="flex items-center justify-between">
				<ModeConfigSummary modeConfig={modeConfig} />
				<Button
					variant="ghost"
					size="sm"
					onClick={onEdit}
				>
					Edit
				</Button>
			</div>
			{children}
		</CardContent>
	</Card>
);
