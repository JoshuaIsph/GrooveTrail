'use client';

import { Button, Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui';
import type { BuildingCreateDTO, BuildingDTO } from '@/generated-skeleton-api';
import { DoorOpen, PenLine, Plus, Trash2 } from 'lucide-react';
import { Fragment, useState } from 'react';
import { RoomsSection } from '../room/RoomsSection';
import { BuildingDeleteDialog } from './BuildingDeleteDialog';
import { BuildingDialog } from './BuildingDialog';

type TBuildingsListProps = {
	buildings: BuildingDTO[];
	netId: number;
	onAddBuilding: (building: BuildingDTO) => Promise<void>;
	onUpdateBuilding: (building: BuildingDTO) => Promise<void>;
	onDeleteBuilding: (buildingId: number) => Promise<void>;
};

export function BuildingsList({
	buildings,
	netId,
	onAddBuilding,
	onUpdateBuilding,
	onDeleteBuilding,
}: TBuildingsListProps) {
	const [showAddDialog, setShowAddDialog] = useState(false);
	const [showEditDialog, setShowEditDialog] = useState(false);
	const [showDeleteDialog, setShowDeleteDialog] = useState(false);
	const [selectedBuilding, setSelectedBuilding] = useState<BuildingDTO | null>(null);
	const [isLoading, setIsLoading] = useState(false);
	const [expandedBuildingId, setExpandedBuildingId] = useState<number | null>(null);

	const handleAddBuilding = async (building: BuildingCreateDTO) => {
		setIsLoading(true);
		try {
			await onAddBuilding(building as BuildingDTO);
			setShowAddDialog(false);
		} catch (error) {
			console.error('Error adding building:', error);
		} finally {
			setIsLoading(false);
		}
	};

	const handleUpdateBuilding = async (building: BuildingDTO) => {
		setIsLoading(true);
		try {
			await onUpdateBuilding(building);
			setShowEditDialog(false);
		} catch (error) {
			console.error('Error updating building:', error);
		} finally {
			setIsLoading(false);
		}
	};

	const handleDeleteBuilding = async () => {
		if (!selectedBuilding?.id) return;

		setIsLoading(true);
		try {
			await onDeleteBuilding(selectedBuilding.id);
			setShowDeleteDialog(false);
		} catch (error) {
			console.error('Error deleting building:', error);
		} finally {
			setIsLoading(false);
		}
	};

	return (
		<>
			<div className="mb-4 flex items-center justify-between">
				<Button onClick={() => setShowAddDialog(true)}>
					<Plus />
					Add Building
				</Button>
			</div>

			<Table className="overflow-hidden rounded-md">
				<TableHeader>
					<TableRow>
						<TableHead>Name</TableHead>
						<TableHead>Description</TableHead>
						<TableHead>Address</TableHead>
						<TableHead className="text-right">Actions</TableHead>
					</TableRow>
				</TableHeader>
				<TableBody>
					{buildings.map((building) => {
						const isExpanded = expandedBuildingId === building.id;

						return (
							<Fragment key={building.id}>
								<TableRow>
									<TableCell>
										<div>{building.name}</div>
									</TableCell>
									<TableCell>{building.description}</TableCell>
									<TableCell>{building.address}</TableCell>
									<TableCell className="text-right">
										<div className="flex justify-end gap-2">
											<Button
												variant="outline"
												size="sm"
												onClick={() => setExpandedBuildingId(isExpanded ? null : (building.id ?? null))}
											>
												<DoorOpen className="mr-1 h-4 w-4" />
												Rooms
											</Button>
											<Button
												variant="outline"
												size="sm"
												onClick={() => {
													setSelectedBuilding(building);
													setShowEditDialog(true);
												}}
											>
												<PenLine className="h-4 w-4" />
												<span className="sr-only">Edit</span>
											</Button>
											<Button
												variant="destructive"
												size="sm"
												onClick={() => {
													setSelectedBuilding(building);
													setShowDeleteDialog(true);
												}}
											>
												<Trash2 className="h-4 w-4" />
												<span className="sr-only">Delete</span>
											</Button>
										</div>
									</TableCell>
								</TableRow>

								{isExpanded && (
									<TableRow className="bg-muted">
										<TableCell colSpan={4}>
											<RoomsSection
												building={building}
												netId={netId}
											/>
										</TableCell>
									</TableRow>
								)}
							</Fragment>
						);
					})}
				</TableBody>
			</Table>

			<BuildingDialog
				isOpen={showAddDialog}
				building={null}
				isNewBuilding={true}
				onClose={() => setShowAddDialog(false)}
				onSubmit={handleAddBuilding}
				isLoading={isLoading}
			/>

			<BuildingDialog
				isOpen={showEditDialog}
				building={selectedBuilding}
				isNewBuilding={false}
				onClose={() => setShowEditDialog(false)}
				onSubmit={handleUpdateBuilding}
				isLoading={isLoading}
			/>

			<BuildingDeleteDialog
				isOpen={showDeleteDialog}
				building={selectedBuilding}
				onClose={() => setShowDeleteDialog(false)}
				onDelete={handleDeleteBuilding}
				isLoading={isLoading}
			/>
		</>
	);
}
