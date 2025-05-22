'use client';

import {
	Button,
	Dialog,
	DialogClose,
	DialogContent,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	Input,
	Label,
	Select,
	SelectContent,
	SelectItem,
	SelectTrigger,
	SelectValue,
} from '@/components/ui';
import {
	BuildingControllerApi,
	ClusterControllerApi,
	RaspberryControllerApi,
	RaspberryDTO,
	RoomControllerApi,
	RoomDTO,
	SensorStationCreateDTO,
	SensorStationDTO,
} from '@/generated-skeleton-api';
import { Check, X } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';

type TSensorStationDialogProps = {
	isOpen: boolean;
	station: SensorStationDTO | null;
	isNew: boolean;
	contextNetId: number;
	contextRaspberryId?: number;
	contextRoomId?: number;
	onClose: () => void;
	onSubmit: (dto: SensorStationCreateDTO | SensorStationDTO) => Promise<void>;
	isLoading?: boolean;
};

export function SensorStationDialog({
	isOpen,
	station,
	isNew,
	contextNetId,
	contextRaspberryId,
	contextRoomId,
	onClose,
	onSubmit,
	isLoading = false,
}: TSensorStationDialogProps) {
	const [form, setForm] = useState<SensorStationCreateDTO>({
		macAddress: '',
		raspberryId: contextRaspberryId,
		roomId: contextRoomId,
	});

	const clusterControllerApi = useMemo(() => new ClusterControllerApi(), []);
	const raspApi = useMemo(() => new RaspberryControllerApi(), []);
	const buildApi = useMemo(() => new BuildingControllerApi(), []);
	const roomApi = useMemo(() => new RoomControllerApi(), []);

	const [rasps, setRasps] = useState<RaspberryDTO[]>([]);
	const [rooms, setRooms] = useState<RoomDTO[]>([]);

	useEffect(() => {
		async function load() {
			try {
				const { data: clusters } = await clusterControllerApi.getClustersByNet({ netId: contextNetId });
				const raspPromises = clusters.map((cluster) =>
					clusterControllerApi.getAllRaspberriesByCluster({ id: cluster.id! })
				);

				const raspResults = await Promise.all(raspPromises);
				const allRaspberries = raspResults.flatMap((res) => res.data);

				setRasps(allRaspberries);
			} catch (e) {
				console.error('Error fetching raspberries:', e);
			}
		}

		void load();
	}, [raspApi, contextNetId, clusterControllerApi]);

	useEffect(() => {
		if (!isOpen) return;
		const loadRooms = async () => {
			try {
				let allRooms: RoomDTO[] = [];
				const bres = await buildApi.getBuildingsByNet({ netId: contextNetId });
				const lists = await Promise.all(
					bres.data.map((b) => buildApi.getRoomsByBuilding({ id: b.id! }).then((r) => r.data))
				);
				allRooms = lists.flat();

				// getSensorStation1 for each room and if it has a sensor station, dont add it to the list
				const roomsWithStation = await Promise.all(
					allRooms.map((room) => roomApi.getSensorStation1({ id: room.id! }).then((res) => res.data))
				);
				console.log('Rooms with stations:', roomsWithStation);

				const filteredRooms = allRooms.filter((_, index) => {
					const roomWithStation = roomsWithStation[index];
					return !roomWithStation?.id;
				});

				setRooms(filteredRooms);
			} catch (e) {
				console.error('Error loading rooms:', e);
			}
		};
		void loadRooms();
	}, [isOpen, buildApi, contextNetId, roomApi]);

	useEffect(() => {
		if (station && !isNew) {
			setForm({
				macAddress: station.macAddress ?? '',
				raspberryId: station.raspberryId,
				roomId: station.roomId,
			});
		} else {
			setForm({
				macAddress: '',
				raspberryId: contextRaspberryId,
				roomId: contextRoomId,
			});
		}
	}, [station, isNew, contextRaspberryId, contextRoomId]);

	const handleSubmit = () => {
		if (isNew) {
			void onSubmit(form);
		} else if (station) {
			void onSubmit({ ...station, ...form });
		}
	};

	const isFormValid = form.macAddress?.trim() !== '' && form.raspberryId != null && form.roomId != null;

	return (
		<Dialog
			open={isOpen}
			onOpenChange={(o) => !o && onClose()}
		>
			<DialogContent className="sm:max-w-[500px]">
				<DialogHeader>
					<DialogTitle>{isNew ? 'Add Sensor Station' : 'Edit Sensor Station'}</DialogTitle>
				</DialogHeader>

				<div className="space-y-4">
					<div className="space-y-1">
						<Label htmlFor="mac">MAC Address</Label>
						<Input
							id="mac"
							value={form.macAddress}
							onChange={(e) => setForm((f) => ({ ...f, macAddress: e.target.value }))}
						/>
					</div>

					<div className="flex flex-row items-center gap-4">
						<div className="w-full space-y-1">
							<Label htmlFor="rasp-select">Raspberry</Label>
							<Select
								value={String(form.raspberryId ?? '')}
								onValueChange={(val) =>
									setForm((f) => ({
										...f,
										raspberryId: val === '' ? undefined : Number(val),
									}))
								}
							>
								<SelectTrigger
									className="w-full"
									id="rasp-select"
								>
									<SelectValue placeholder="Select Raspberry" />
								</SelectTrigger>
								<SelectContent>
									{rasps.length === 0 ? (
										<SelectItem
											value="__no_rps__"
											disabled
										>
											No RPs available
										</SelectItem>
									) : (
										rasps.map((r) => (
											<SelectItem
												key={r.id}
												value={String(r.id!)}
											>
												{r.ipAddress}
											</SelectItem>
										))
									)}
								</SelectContent>
							</Select>
						</div>
						<div className="w-full space-y-1">
							<Label htmlFor="room-select">Room</Label>
							<Select
								value={String(form.roomId ?? '')}
								onValueChange={(val) =>
									setForm((f) => ({
										...f,
										roomId: val === '' ? undefined : Number(val),
									}))
								}
							>
								<SelectTrigger
									className="w-full"
									id="room-select"
								>
									<SelectValue placeholder="Select Room" />
								</SelectTrigger>
								<SelectContent>
									{rooms.length === 0 ? (
										<SelectItem
											value="__no_rooms__"
											disabled
										>
											No rooms available
										</SelectItem>
									) : (
										rooms.map((rm) => (
											<SelectItem
												key={rm.id}
												value={String(rm.id!)}
											>
												{rm.name}
											</SelectItem>
										))
									)}
								</SelectContent>
							</Select>
						</div>
					</div>
				</div>

				<DialogFooter>
					<DialogClose asChild>
						<Button
							type="button"
							variant="outline"
						>
							<X /> Cancel
						</Button>
					</DialogClose>
					<Button
						type="button"
						onClick={handleSubmit}
						disabled={isLoading || !isFormValid}
					>
						<Check /> {isNew ? 'Create' : 'Save'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
