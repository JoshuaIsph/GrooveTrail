import { ClusterPlaybackControl } from './ClusterPlaybackControl';

export function ClusterPage() {
	return (
		<>
			<div className="mb-4">
				<h2 className="text-2xl font-semibold">Cluster Management</h2>
			</div>
			<div className="grid gap-6 md:grid-cols-2">
				<ClusterPlaybackControl
					clusterId="cluster-1"
					clusterName="Main Floor"
					currentPlaylist="Summer Hits 2023"
					currentSong="Blinding Lights - The Weeknd"
					isPlaying={true}
				/>
				<ClusterPlaybackControl
					clusterId="cluster-2"
					clusterName="Second Floor"
					currentPlaylist="Chill Lounge"
					currentSong="Midnight City - M83"
					isPlaying={false}
				/>
				<ClusterPlaybackControl
					clusterId="cluster-3"
					clusterName="Conference Rooms"
					currentPlaylist="Focus Ambient"
					currentSong="No playback active"
					isPlaying={false}
				/>
			</div>
		</>
	);
}
