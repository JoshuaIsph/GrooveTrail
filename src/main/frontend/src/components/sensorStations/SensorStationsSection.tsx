'use client';

import { Button, Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui';
import {
	RoomControllerApi,
	SensorStationControllerApi,
	SensorStationCreateDTO,
	SensorStationDTO,
} from '@/generated-skeleton-api';
import { PenLine, Plus, Trash2 } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';
import { SensorStationDeleteDialog } from './SensorStationDeleteDialog';
import { SensorStationDialog } from './SensorStationDialog';

type TSensorStationSectionProps = {
	raspberryId?: number;
	roomId?: number;
	contextNetId: number;
};

export function SensorStationsSection({ contextNetId, raspberryId, roomId }: TSensorStationSectionProps) {
	const api = useMemo(() => new SensorStationControllerApi(), []);
	const roomControllerApi = useMemo(() => new RoomControllerApi(), []);
	const [stations, setStations] = useState<SensorStationDTO[]>([]);
	const [loading, setLoading] = useState(false);

	const [showAdd, setShowAdd] = useState(false);
	const [showEdit, setShowEdit] = useState(false);
	const [showDelete, setShowDelete] = useState(false);
	const [selected, setSelected] = useState<SensorStationDTO | null>(null);

	const fetch = useCallback(async () => {
		setLoading(true);
		try {
			if (!raspberryId && !roomId) {
				setLoading(false);
				return;
			}

			if (roomId) {
				const res = await roomControllerApi.getSensorStation1({ id: roomId });
				setStations([res.data]);
				setLoading(false);
				return;
			}

			if (raspberryId) {
				const res = await api.getSensorStationsByRaspberry({ raspberryId: raspberryId });
				setStations(res.data);
				setLoading(false);
				return;
			}
			toast.error('No Raspberry or Room ID provided');
		} catch (e) {
			console.error(e);
		} finally {
			setLoading(false);
		}
	}, [api, raspberryId, roomId, roomControllerApi]);

	useEffect(() => {
		void fetch();
	}, [fetch]);

	const handleAdd = async (dto: SensorStationCreateDTO) => {
		setLoading(true);
		try {
			await api.createSensorStation({ sensorStationCreateDTO: dto });
			await fetch();
			toast.success('Sensor station added successfully');
		} catch (error) {
			console.error('Error adding sensor station:', error);
			toast.error('Error adding sensor station');
		} finally {
			setShowAdd(false);
			setLoading(false);
		}
	};

	const handleUpdate = async (dto: SensorStationDTO) => {
		if (!dto.id) return;
		setLoading(true);
		try {
			await api.updateSensorStation({ id: dto.id, sensorStationDTO: dto });
			await fetch();
			toast.success('Sensor station updated successfully');
		} catch (error) {
			console.error('Error updating sensor station:', error);
			toast.error('Error updating sensor station');
		} finally {
			setShowEdit(false);
			setLoading(false);
		}
	};

	const handleDelete = async () => {
		if (!selected?.id) return;
		setLoading(true);
		try {
			await api.deleteSensorStation({ id: selected.id });
			await fetch();
			toast.success('Sensor station deleted successfully');
		} catch (error) {
			console.error('Error deleting sensor station:', error);
			toast.error('Error deleting sensor station');
		} finally {
			setShowDelete(false);
			setLoading(false);
		}
	};

	if (loading) {
		return (
			<div className="flex flex-col items-center justify-center py-10">
				<p className="mb-4 text-muted-foreground">Loading...</p>
			</div>
		);
	}

	return (
		<>
			{roomId && stations.length > 0 ? null : (
				<div className="mb-4 flex">
					<Button
						className="max-md:w-full"
						type="button"
						size="sm"
						onClick={() => setShowAdd(true)}
					>
						<Plus /> Add Sensor
					</Button>
				</div>
			)}

			{stations.length === 0 ? (
				<div className="flex flex-col items-center justify-center py-10">
					<p className="mb-4 text-muted-foreground">No sensor stations found</p>
				</div>
			) : (
				<Table className="overflow-hidden rounded-md">
					<TableHeader className="border-b">
						<TableRow>
							<TableHead>MAC Address</TableHead>
							<TableHead className="text-right">Actions</TableHead>
						</TableRow>
					</TableHeader>
					<TableBody>
						{stations.map((s) => (
							<TableRow key={s.id}>
								<TableCell>{s.macAddress}</TableCell>
								<TableCell className="flex justify-end gap-2">
									<Button
										type="button"
										size="sm"
										variant="outline"
										onClick={() => {
											setSelected(s);
											setShowEdit(true);
										}}
									>
										<PenLine />
									</Button>
									<Button
										type="button"
										size="sm"
										variant="destructive"
										onClick={() => {
											setSelected(s);
											setShowDelete(true);
										}}
									>
										<Trash2 />
									</Button>
								</TableCell>
							</TableRow>
						))}
					</TableBody>
				</Table>
			)}

			<SensorStationDialog
				isOpen={showAdd}
				station={null}
				isNew
				contextRaspberryId={raspberryId}
				contextRoomId={roomId}
				contextNetId={contextNetId}
				onClose={() => setShowAdd(false)}
				onSubmit={async (dto) => {
					await handleAdd(dto as SensorStationCreateDTO);
				}}
				isLoading={loading}
			/>

			<SensorStationDialog
				isOpen={showEdit}
				station={selected}
				isNew={false}
				contextRaspberryId={raspberryId}
				contextRoomId={roomId}
				contextNetId={contextNetId}
				onClose={() => setShowEdit(false)}
				onSubmit={async (dto) => {
					await handleUpdate(dto as SensorStationDTO);
				}}
				isLoading={loading}
			/>

			<SensorStationDeleteDialog
				isOpen={showDelete}
				station={selected}
				onClose={() => setShowDelete(false)}
				deleteAction={handleDelete}
				isLoading={loading}
			/>
		</>
	);
}
