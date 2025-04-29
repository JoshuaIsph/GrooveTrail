import {
	ClusterPlaybackControl,
	Header,
	PlaylistPage,
	RoomStatus,
	Tabs,
	TabsContent,
	TabsList,
	TabsTrigger,
} from '@/components';
import { useUser } from '@/Contexts';

export function DashboardPage() {
	const { getCurrentUser, isNetAdmin } = useUser();
	const user = getCurrentUser();
	console.log(user);

	return (
		<div className="min-h-screen bg-background">
			<Header
				user={user}
				isNetAdmin={isNetAdmin()}
			/>

			<main className="container mx-auto px-4 py-6 sm:px-6 lg:px-8">
				<Tabs
					defaultValue="playlists"
					className="w-full"
				>
					<TabsList className="mb-8 grid w-full grid-cols-3">
						<TabsTrigger value="playlists">Playlists</TabsTrigger>
						<TabsTrigger value="clusters">Clusters</TabsTrigger>
						<TabsTrigger value="rooms">Rooms</TabsTrigger>
					</TabsList>

					<TabsContent value="playlists">
						<PlaylistPage />
					</TabsContent>

					<TabsContent value="clusters">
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
					</TabsContent>

					<TabsContent value="rooms">
						<div className="mb-4">
							<h2 className="text-2xl font-semibold">Room Status</h2>
						</div>
						<div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
							<RoomStatus
								roomName="Meeting Room 1"
								clusterId="cluster-1"
								clusterName="Main Floor"
								isPlaying={true}
								isEcoMode={true}
								lastMotionDetected="2 minutes ago"
							/>
							<RoomStatus
								roomName="Lobby"
								clusterId="cluster-1"
								clusterName="Main Floor"
								isPlaying={true}
								isEcoMode={false}
								lastMotionDetected="Just now"
							/>
							<RoomStatus
								roomName="Office Area"
								clusterId="cluster-2"
								clusterName="Second Floor"
								isPlaying={false}
								isEcoMode={true}
								lastMotionDetected="15 minutes ago"
							/>
						</div>
					</TabsContent>
				</Tabs>
			</main>
		</div>
	);
}
