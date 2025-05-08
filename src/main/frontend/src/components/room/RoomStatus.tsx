import { Eye, PauseCircle, PlayCircle, SkipForward } from 'lucide-react';
import { Button, Card, CardContent, CardHeader, CardTitle, Label, Switch } from '../ui';

type TRoomStatusProps = {
	roomName: string;
	clusterId: string;
	clusterName: string;
	isPlaying: boolean;
	isEcoMode: boolean;
	lastMotionDetected: string;
};

export function RoomStatus({
	roomName,
	clusterId,
	clusterName,
	isPlaying,
	isEcoMode,
	lastMotionDetected,
}: TRoomStatusProps) {
	console.log(clusterId);
	return (
		<Card className="min-h-[220px]">
			<CardHeader className="pb-2">
				<CardTitle>{roomName}</CardTitle>
			</CardHeader>
			<CardContent className="flex flex-col">
				<div className="flex-grow space-y-4">
					<div>
						<div className="text-sm font-medium">Cluster</div>
						<div className="text-muted-foreground">{clusterName}</div>
					</div>

					<div className="flex items-center justify-between">
						<div className="flex flex-col space-y-1">
							<Label htmlFor={`eco-mode-${roomName}`}>Eco Mode</Label>
							<span className="text-sm text-muted-foreground">Auto play/stop with motion</span>
						</div>
						<Switch
							id={`eco-mode-${roomName}`}
							checked={isEcoMode}
						/>
					</div>

					{isEcoMode && (
						<div>
							<div className="text-sm font-medium">Last Motion</div>
							<div className="flex items-center text-muted-foreground">
								<Eye className="mr-1 h-3 w-3" />
								{lastMotionDetected}
							</div>
						</div>
					)}
				</div>

				<div className="mt-auto pt-4">
					<div className="flex space-x-2">
						{isPlaying ? (
							<Button
								variant="outline"
								className="flex-1"
							>
								<PauseCircle className="mr-2 h-4 w-4" />
								Stop
							</Button>
						) : (
							<Button
								variant="outline"
								className="flex-1"
							>
								<PlayCircle className="mr-2 h-4 w-4" />
								Start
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
