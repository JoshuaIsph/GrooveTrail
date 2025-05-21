'use client';

import {
	Button,
	Card,
	CardContent,
	Table,
	TableBody,
	TableCell,
	TableHead,
	TableHeader,
	TableRow,
} from '@/components/ui';
import type { RoomDTO } from '@/generated-skeleton-api';
import { Database, DoorOpen, PenLine, Trash2 } from 'lucide-react';
import { Fragment, useState } from 'react';
import { SensorStationsSection } from '../sensorStations/SensorStationsSection';

type TRoomsListProps = {
	rooms: RoomDTO[];
	buildingId: number;
	netId: number;
	onEditRoom: (room: RoomDTO) => void;
	onDeleteRoom: (room: RoomDTO) => void;
};

export function RoomsList({ rooms, onEditRoom, onDeleteRoom }: TRoomsListProps) {
	const [expandedRoomId, setExpandedRoomId] = useState<number | null>(null);

	if (rooms.length === 0) {
		return (
			<Card>
				<CardContent className="flex flex-col items-center justify-center py-10">
					<DoorOpen className="mb-4 h-10 w-10 text-muted-foreground" />
					<p className="mb-4 text-muted-foreground">No rooms found</p>
				</CardContent>
			</Card>
		);
	}

	return (
		<Table>
			<TableHeader className="border-b">
				<TableRow>
					<TableHead>Name</TableHead>
					<TableHead>Mode Config</TableHead>
					<TableHead className="text-right">Actions</TableHead>
				</TableRow>
			</TableHeader>
			<TableBody>
				{rooms.map((room) => {
					const isExpanded = expandedRoomId === room.id;
					return (
						<Fragment key={room.id}>
							<TableRow>
								<TableCell className="flex max-w-[40%] flex-col gap-1">
									<div>{room.name}</div>
									<div className="text-sm text-muted-foreground">{room.description}</div>
								</TableCell>

								<TableCell>
									<div className="flex flex-col gap-1 text-xs">
										{room.modeConfig?.eco && <div>Eco Mode: On</div>}
										{room.modeConfig?.nightMode && <div>Night Mode: On</div>}
										{room.modeConfig?.assignedTimedPlaybacks && room.modeConfig?.assignedTimedPlaybacks?.length > 0 && (
											<div>Assigned Playbacks: {room.modeConfig.assignedTimedPlaybacks.length}</div>
										)}
									</div>
								</TableCell>

								<TableCell className="text-right">
									<div className="flex justify-end gap-2">
										<Button
											type="button"
											size="sm"
											variant="outline"
											onClick={() => setExpandedRoomId(isExpanded ? null : room.id!)}
										>
											<Database />
										</Button>
										<Button
											type="button"
											variant="outline"
											size="sm"
											onClick={() => onEditRoom(room)}
										>
											<PenLine className="h-4 w-4" />
											<span className="sr-only">Edit</span>
										</Button>
										<Button
											type="button"
											variant="destructive"
											size="sm"
											onClick={() => onDeleteRoom(room)}
										>
											<Trash2 className="h-4 w-4" />
											<span className="sr-only">Delete</span>
										</Button>
									</div>
								</TableCell>
							</TableRow>

							{isExpanded && (
								<TableRow className="bg-background">
									<TableCell colSpan={4}>
										<SensorStationsSection roomId={room.id} />
									</TableCell>
								</TableRow>
							)}
						</Fragment>
					);
				})}
			</TableBody>
		</Table>
	);
}
