import { PauseCircle, PlayCircle, SkipForward } from 'lucide-react';
import { Button, Card, CardContent, CardHeader, CardTitle, Progress } from '../ui';

type TClusterPlaybackControlProps = {
	clusterName: string;
	currentPlaylist: string;
	currentSong: string;
	isPlaying: boolean;
	clusterId?: string;
};

export function ClusterPlaybackControl({
	clusterName,
	currentPlaylist,
	currentSong,
	isPlaying,
	clusterId,
}: TClusterPlaybackControlProps) {
	console.log(clusterId);
	return (
		<Card>
			<CardHeader className="pb-2">
				<CardTitle>{clusterName}</CardTitle>
			</CardHeader>
			<CardContent>
				<div className="space-y-4">
					<div>
						<div className="text-sm font-medium">Current Playlist</div>
						<div className="text-lg">{currentPlaylist}</div>
					</div>

					<div>
						<div className="text-sm font-medium">Now Playing</div>
						<div className="text-muted-foreground">{currentSong}</div>
					</div>

					{isPlaying && (
						<Progress
							value={45}
							className="h-2"
						/>
					)}

					<div className="flex space-x-2">
						{isPlaying ? (
							<Button
								variant="outline"
								className="flex-1"
							>
								<PauseCircle className="mr-2 h-4 w-4" />
								Stop Playback
							</Button>
						) : (
							<Button
								variant="outline"
								className="flex-1"
								disabled={currentSong === 'No playback active'}
							>
								<PlayCircle className="mr-2 h-4 w-4" />
								Resume Playback
							</Button>
						)}

						<Button
							variant="outline"
							disabled={!isPlaying}
						>
							<SkipForward className="h-4 w-4" />
						</Button>
					</div>
				</div>
			</CardContent>
		</Card>
	);
}
