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
import { DoorOpen, PenLine, ScanEye, Trash2 } from 'lucide-react';
import { Fragment, useState } from 'react';
import { SensorStationsSection } from '../sensorStations/SensorStationsSection';

type TRoomsListProps = {
	rooms: RoomDTO[];
	contextNetId: number;
	onEditRoom: (room: RoomDTO) => void;
	onDeleteRoom: (room: RoomDTO) => void;
};

export function RoomsList({ rooms, contextNetId, onEditRoom, onDeleteRoom }: TRoomsListProps) {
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
		<>
			<div className="space-y-4 md:hidden">
				{rooms.map((room) => {
					const isExpanded = expandedRoomId === room.id;
					return (
						<Card
							key={room.id}
							className="overflow-hidden"
						>
							<CardContent>
								<div className="flex justify-between">
									<div>
										<h3 className="font-medium">
											{room.id}: {room.name}
										</h3>
										<p className="text-sm text-muted-foreground">{room.description}</p>
										<div className="mt-2 space-y-1 text-xs text-muted-foreground">
											{room.modeConfig && (
												<div>
													Eco Mode:{' '}
													{room.modeConfig.eco === true ? 'On' : room.modeConfig.eco === false ? 'Off' : 'Inherited'}
												</div>
											)}
											{room.modeConfig && (
												<div>
													Night Mode:{' '}
													{room.modeConfig.nightMode === true
														? 'On'
														: room.modeConfig.nightMode === false
															? 'Off'
															: 'Inherited'}
												</div>
											)}
											{room.modeConfig?.assignedTimedPlaybacks &&
												room.modeConfig?.assignedTimedPlaybacks?.length > 0 && (
													<div>Playbacks: {room.modeConfig.assignedTimedPlaybacks.length}</div>
												)}
										</div>
									</div>
									<div className="flex flex-col space-y-2">
										<Button
											size="sm"
											variant="outline"
											onClick={() => setExpandedRoomId(isExpanded ? null : room.id!)}
										>
											<ScanEye className="h-4 w-4" /> Sensors
										</Button>
										<Button
											size="sm"
											variant="outline"
											onClick={() => onEditRoom(room)}
										>
											<PenLine className="h-4 w-4" />
										</Button>
										<Button
											size="sm"
											variant="destructive"
											onClick={() => onDeleteRoom(room)}
										>
											<Trash2 className="h-4 w-4" />
										</Button>
									</div>
								</div>

								{isExpanded && (
									<div className="mt-4 overflow-hidden rounded-md bg-muted">
										<SensorStationsSection
											roomId={room.id}
											contextNetId={contextNetId}
										/>
									</div>
								)}
							</CardContent>
						</Card>
					);
				})}
			</div>

			<div className="hidden overflow-x-auto rounded-md md:block">
				<Table className="min-w-[600px]">
					<TableHeader className="border-b">
						<TableRow>
							<TableHead>ID</TableHead>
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
										<TableCell>{room.id}</TableCell>
										<TableCell className="flex flex-col gap-1">
											<div>{room.name}</div>
											<div className="text-sm text-muted-foreground">{room.description}</div>
										</TableCell>
										<TableCell>
											<div className="flex flex-col gap-1 text-xs text-muted-foreground">
												{room.modeConfig && (
													<div>
														Eco Mode:{' '}
														{room.modeConfig.eco === true ? 'On' : room.modeConfig.eco === false ? 'Off' : 'Inherited'}
													</div>
												)}
												{room.modeConfig && (
													<div>
														Night Mode:{' '}
														{room.modeConfig.nightMode === true
															? 'On'
															: room.modeConfig.nightMode === false
																? 'Off'
																: 'Inherited'}
													</div>
												)}
												{room.modeConfig?.assignedTimedPlaybacks &&
													room.modeConfig?.assignedTimedPlaybacks?.length > 0 && (
														<div>Playbacks: {room.modeConfig.assignedTimedPlaybacks.length}</div>
													)}
											</div>
										</TableCell>
										<TableCell className="space-x-2 text-right">
											<Button
												size="sm"
												variant="outline"
												onClick={() => setExpandedRoomId(isExpanded ? null : room.id!)}
											>
												<ScanEye className="h-4 w-4" />
												Sensors
											</Button>
											<Button
												size="sm"
												variant="outline"
												onClick={() => onEditRoom(room)}
											>
												<PenLine className="h-4 w-4" />
											</Button>
											<Button
												size="sm"
												variant="destructive"
												onClick={() => onDeleteRoom(room)}
											>
												<Trash2 className="h-4 w-4" />
											</Button>
										</TableCell>
									</TableRow>

									{isExpanded && (
										<TableRow className="bg-background">
											<TableCell colSpan={3}>
												<SensorStationsSection
													roomId={room.id}
													contextNetId={contextNetId}
												/>
											</TableCell>
										</TableRow>
									)}
								</Fragment>
							);
						})}
					</TableBody>
				</Table>
			</div>
		</>
	);
}
