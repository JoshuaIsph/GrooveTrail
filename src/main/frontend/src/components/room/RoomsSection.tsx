'use client';

import { Button } from '@/components/ui';
import {
	BuildingControllerApi,
	RoomControllerApi,
	RoomCreateDTO,
	type BuildingDTO,
	type RoomDTO,
} from '@/generated-skeleton-api';
import { registerRefetchHandler } from '@/utilities';
import { Plus } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';
import { RoomDeleteDialog } from './RoomDeleteDialog';
import { RoomDialog } from './RoomDialog';
import { RoomsList } from './RoomsList';

type TRoomsSectionProps = {
	building: BuildingDTO;
	netId: number;
};

export const RoomsSection: React.FC<TRoomsSectionProps> = ({ building, netId }) => {
	const buildingControllerApi = useMemo(() => new BuildingControllerApi(), []);
	const roomControllerApi = useMemo(() => new RoomControllerApi(), []);

	const [rooms, setRooms] = useState<RoomDTO[]>([]);
	const [showAddDialog, setShowAddDialog] = useState(false);
	const [showEditDialog, setShowEditDialog] = useState(false);
	const [showDeleteDialog, setShowDeleteDialog] = useState(false);
	const [selectedRoom, setSelectedRoom] = useState<RoomDTO | null>(null);
	const [isLoading, setIsLoading] = useState(false);

	const fetchRooms = useCallback(async () => {
		if (!building.id) return;

		setIsLoading(true);
		try {
			const res = await buildingControllerApi.getRoomsByBuilding({ id: building?.id });
			setRooms(res.data);
		} catch (e) {
			console.error(e);
			toast.error('Error loading rooms');
		} finally {
			setIsLoading(false);
		}
	}, [building, buildingControllerApi]);

	useEffect(() => {
		void fetchRooms();
	}, [fetchRooms]);

	useEffect(() => {
		if (!building.id) return;

		const unregisterRooms = registerRefetchHandler('ROOM', () => {
			void fetchRooms();
		});
		return () => {
			unregisterRooms();
		};
	}, [fetchRooms, building.id]);

	const handleAddRoom = async (room: RoomCreateDTO) => {
		if (!building.id) return;
		setIsLoading(true);

		try {
			const res = await buildingControllerApi.addNewRoomToBuilding({
				id: building.id,
				roomCreateDTO: room,
			});
			setRooms(res.data.rooms ?? []);
			toast.success('Room added successfully');
		} catch (error) {
			console.error('Error adding room:', error);
			toast.error('Error adding room');
		} finally {
			setShowAddDialog(false);
			setIsLoading(false);
		}
	};

	const handleUpdateRoom = async (room: RoomDTO) => {
		if (!room.id) return;
		setIsLoading(true);

		try {
			const res = await roomControllerApi.updateRoom({
				id: room.id,
				roomDTO: room,
			});
			setRooms((prev) => prev.map((r) => (r.id === room.id ? res.data : r)));
			toast.success('Room updated successfully');
		} catch (error) {
			console.error('Error updating room:', error);
			toast.error('Error updating room');
		} finally {
			setShowEditDialog(false);
			setIsLoading(false);
		}
	};

	const handleDeleteRoom = async () => {
		if (!selectedRoom?.id) return;
		setIsLoading(true);
		try {
			await roomControllerApi.deleteRoom({ id: selectedRoom.id });
			setRooms((prev) => prev.filter((r) => r.id !== selectedRoom.id));
			toast.success('Room deleted successfully');
		} catch (error) {
			console.error('Error deleting room:', error);
			toast.error('Error deleting room');
		} finally {
			setShowDeleteDialog(false);
			setIsLoading(false);
		}
	};

	if (isLoading) {
		return (
			<div className="flex h-full items-center justify-center">
				<p className="text-muted-foreground">Loading Rooms...</p>
			</div>
		);
	}

	return (
		<>
			<div className="mb-2 flex items-center justify-between">
				<Button
					className="max-md:w-full"
					size="sm"
					onClick={() => setShowAddDialog(true)}
				>
					<Plus />
					Add Room
				</Button>
			</div>

			<RoomsList
				rooms={rooms}
				contextNetId={netId}
				onEditRoom={(room: RoomDTO) => {
					setSelectedRoom(room);
					setShowEditDialog(true);
				}}
				onDeleteRoom={(room: RoomDTO) => {
					setSelectedRoom(room);
					setShowDeleteDialog(true);
				}}
			/>

			<RoomDialog
				isOpen={showAddDialog}
				room={null}
				netId={netId}
				isNewRoom={true}
				onClose={() => setShowAddDialog(false)}
				onSubmit={handleAddRoom}
				isLoading={isLoading}
			/>

			<RoomDialog
				isOpen={showEditDialog}
				room={selectedRoom}
				netId={netId}
				isNewRoom={false}
				onClose={() => setShowEditDialog(false)}
				onSubmit={handleUpdateRoom}
				isLoading={isLoading}
			/>

			<RoomDeleteDialog
				isOpen={showDeleteDialog}
				room={selectedRoom}
				onClose={() => setShowDeleteDialog(false)}
				onDelete={handleDeleteRoom}
				isLoading={isLoading}
			/>
		</>
	);
};
