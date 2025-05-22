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
	RaspberryControllerApi,
	RaspberryDTO,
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

	const raspApi = useMemo(() => new RaspberryControllerApi(), []);
	const buildApi = useMemo(() => new BuildingControllerApi(), []);

	const [rasps, setRasps] = useState<RaspberryDTO[]>([]);
	const [rooms, setRooms] = useState<RoomDTO[]>([]);

	useEffect(() => {
		async function load() {
			try {
				const r = await raspApi.getAllRaspberries();
				setRasps(r.data);
			} catch (e) {
				console.error('Error fetching raspberries:', e);
			}
		}

		void load();
	}, [raspApi]);

	useEffect(() => {
		if (!isOpen) return;
		const loadRooms = async () => {
			try {
				let allRooms: RoomDTO[] = [];
				const bres = await buildApi.getAllBuildings();
				const lists = await Promise.all(
					bres.data.map((b) => buildApi.getRoomsByBuilding({ id: b.id! }).then((r) => r.data))
				);
				allRooms = lists.flat();
				setRooms(allRooms);
			} catch (e) {
				console.error('Error loading rooms:', e);
			}
		};
		void loadRooms();
	}, [isOpen, buildApi]);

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
									{rasps.map((r) => (
										<SelectItem
											key={r.id}
											value={String(r.id!)}
										>
											{r.id}: {r.ipAddress}
										</SelectItem>
									))}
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
									{rooms.map((rm) => (
										<SelectItem
											key={rm.id}
											value={String(rm.id!)}
										>
											{rm.name}
										</SelectItem>
									))}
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
						disabled={isLoading}
					>
						<Check /> {isNew ? 'Create' : 'Save'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
