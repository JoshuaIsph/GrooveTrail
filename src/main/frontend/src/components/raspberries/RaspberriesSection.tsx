'use client';

import { Button, Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui';
import {
	ClusterControllerApi,
	RaspberryControllerApi,
	RaspberryCreateDTO,
	RaspberryDTO,
} from '@/generated-skeleton-api';
import { PenLine, Plus, ScanEye, Trash2 } from 'lucide-react';
import { Fragment, useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';
import { SensorStationsSection } from '../sensorStations/SensorStationsSection';
import { RaspberryDeleteDialog } from './RaspberryDeleteDialog';
import { RaspberryDialog } from './RaspberryDialog';

type TModalState =
	| { type: 'add' }
	| { type: 'edit'; data: RaspberryDTO }
	| { type: 'delete'; data: RaspberryDTO }
	| null;

type TRaspberriesSectionProps = { clusterId: number; contextNetId: number };

export function RaspberriesSection({ clusterId, contextNetId }: TRaspberriesSectionProps) {
	const clusterApi = useMemo(() => new ClusterControllerApi(), []);
	const raspApi = useMemo(() => new RaspberryControllerApi(), []);
	const [raspberries, setRaspberries] = useState<RaspberryDTO[]>([]);
	const [modalState, setModalState] = useState<TModalState>(null);
	const [isLoading, setIsLoading] = useState(false);
	const [expandedId, setExpandedId] = useState<number | null>(null);

	const fetchRaspberries = useCallback(async () => {
		setIsLoading(true);
		try {
			const res = await clusterApi.getAllRaspberriesByCluster({ id: clusterId });
			setRaspberries(res.data);
		} catch (e) {
			console.error(e);
			toast.error('Error loading raspberries');
		} finally {
			setIsLoading(false);
		}
	}, [clusterApi, clusterId]);

	useEffect(() => {
		void fetchRaspberries();
	}, [fetchRaspberries]);

	const handleAdd = async (data: RaspberryCreateDTO) => {
		setIsLoading(true);
		try {
			const res = await clusterApi.addNewRaspberryToCluster({
				clusterId,
				raspberryCreateDTO: data,
			});
			setRaspberries((prev) => [...prev, res.data]);
			toast.success('Raspberry added successfully');
		} catch (e) {
			console.error(e);
			toast.error('Error adding raspberry');
		} finally {
			setIsLoading(false);
			setModalState(null);
		}
	};

	const handleUpdate = async (data: RaspberryDTO) => {
		if (!data.id) return;
		setIsLoading(true);
		try {
			const res = await raspApi.updateRaspberry({
				id: data.id,
				raspberryDTO: data,
			});
			setRaspberries((prev) => prev.map((r) => (r.id === res.data.id ? res.data : r)));
			toast.success('Raspberry updated successfully');
		} catch (e) {
			console.error(e);
			toast.error('Error updating raspberry');
		} finally {
			setModalState(null);
			setIsLoading(false);
		}
	};

	const handleDelete = async () => {
		if (modalState?.type !== 'delete' || !modalState.data.id) return;

		const id = modalState.data.id;
		setIsLoading(true);
		try {
			await raspApi.deleteRaspberry({ id });
			setRaspberries((prev) => prev.filter((r) => r.id !== id));
			toast.success('Raspberry deleted successfully');
		} catch (e) {
			console.error(e);
			toast.error('Error deleting raspberry');
		} finally {
			setModalState(null);
			setIsLoading(false);
		}
	};

	if (isLoading) {
		return (
			<div className="flex h-10 items-center justify-center">
				<p className="text-muted-foreground">Loading Raspberries...</p>
			</div>
		);
	}

	return (
		<>
			<div className="mb-4 flex">
				<Button
					className="max-md:w-full"
					type="button"
					size="sm"
					onClick={() => setModalState({ type: 'add' })}
				>
					<Plus /> Add Raspberry
				</Button>
			</div>

			{raspberries.length === 0 ? (
				<div className="flex h-10 items-center justify-center">
					<p className="text-muted-foreground">No raspberries found.</p>
				</div>
			) : (
				<Table className="overflow-hidden rounded-md">
					<TableHeader className="border-b">
						<TableRow>
							<TableHead className="max-w-6">ID</TableHead>
							<TableHead>IP</TableHead>
							<TableHead className="text-right">Actions</TableHead>
						</TableRow>
					</TableHeader>
					<TableBody>
						{raspberries.map((r) => {
							const isExpanded = expandedId === r.id;
							return (
								<Fragment key={r.id}>
									<TableRow>
										<TableCell className="max-w-6">{r.id}</TableCell>
										<TableCell>{r.ipAddress}</TableCell>

										<TableCell className="flex justify-end gap-2">
											<Button
												type="button"
												size="sm"
												variant="outline"
												onClick={() => setExpandedId(isExpanded ? null : r.id!)}
											>
												<ScanEye />
												Sensors
											</Button>
											<Button
												size="sm"
												variant="outline"
												onClick={() => setModalState({ type: 'edit', data: r })}
											>
												<PenLine />
											</Button>
											<Button
												size="sm"
												variant="destructive"
												onClick={() => setModalState({ type: 'delete', data: r })}
											>
												<Trash2 />
											</Button>
										</TableCell>
									</TableRow>

									{isExpanded && (
										<TableRow className="bg-background max-md:bg-muted">
											<TableCell colSpan={3}>
												<SensorStationsSection
													raspberryId={r.id}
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
			)}

			<RaspberryDialog
				isOpen={modalState?.type === 'add' || modalState?.type === 'edit'}
				raspberry={modalState?.type === 'edit' ? modalState.data : null}
				isNew={modalState?.type === 'add'}
				onClose={() => setModalState(null)}
				onSubmit={async (dto) => {
					if (modalState?.type === 'add') {
						await handleAdd(dto as RaspberryCreateDTO);
					} else if (modalState?.type === 'edit') {
						await handleUpdate(dto as RaspberryDTO);
					}
				}}
				isLoading={isLoading}
			/>

			<RaspberryDeleteDialog
				isOpen={modalState?.type === 'delete'}
				raspberry={modalState?.type === 'delete' ? modalState.data : null}
				onClose={() => setModalState(null)}
				deleteAction={handleDelete}
			/>
		</>
	);
}
