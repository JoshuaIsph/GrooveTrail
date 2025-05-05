import { RoomStatus } from './RoomStatus';

export function RoomPage() {
	return (
		<>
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
		</>
	);
}
