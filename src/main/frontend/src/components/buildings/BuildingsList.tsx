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
import { useUser } from '@/Contexts';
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

	const { isNetAdmin, isSysAdmin } = useUser();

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
			{isSysAdmin() && (
				<div className="mb-4 flex items-center justify-between">
					<Button
						className="max-md:w-full"
						onClick={() => setShowAddDialog(true)}
					>
						<Plus />
						Add Building
					</Button>
				</div>
			)}

			{buildings.length === 0 ? (
				<div className="flex h-10 items-center justify-center">
					<p className="text-muted-foreground">No buildings found.</p>
				</div>
			) : (
				<>
					<div className="space-y-4 md:hidden">
						{buildings.map((b) => (
							<Card
								key={b.id}
								className="overflow-hidden"
							>
								<CardContent>
									<div className="flex items-start justify-between">
										<div>
											<h3 className="font-medium">{b.name}</h3>
											<p className="text-sm text-muted-foreground">{b.address}</p>
											<p className="mt-1 text-xs text-muted-foreground">{b.description}</p>
										</div>
										<div className="flex flex-col space-y-1">
											<Button
												size="sm"
												variant="outline"
												onClick={() => setExpandedBuildingId(b.id!)}
											>
												<DoorOpen className="mr-1 h-4 w-4" /> Rooms
											</Button>
											<Button
												size="sm"
												variant="outline"
												onClick={() => {
													setSelectedBuilding(b);
													setShowEditDialog(true);
												}}
											>
												<PenLine className="h-4 w-4" />
											</Button>
											<Button
												size="sm"
												variant="destructive"
												onClick={() => {
													setSelectedBuilding(b);
													setShowDeleteDialog(true);
												}}
											>
												<Trash2 className="h-4 w-4" />
											</Button>
										</div>
									</div>

									{expandedBuildingId === b.id && isNetAdmin() && (
										<div className="mt-4">
											<RoomsSection
												building={b}
												netId={netId}
											/>
										</div>
									)}
								</CardContent>
							</Card>
						))}
					</div>

					<div className="hidden overflow-x-auto rounded-md md:block">
						<Table className="min-w-[600px]">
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
												<TableCell>{building.name}</TableCell>
												<TableCell>{building.description}</TableCell>
												<TableCell>{building.address}</TableCell>
												<TableCell className="space-x-2 text-right">
													{isNetAdmin() && (
														<Button
															size="sm"
															variant="outline"
															onClick={() => setExpandedBuildingId(isExpanded ? null : building.id!)}
														>
															<DoorOpen className="mr-1 h-4 w-4" /> Rooms
														</Button>
													)}
													{isSysAdmin() && (
														<>
															<Button
																size="sm"
																variant="outline"
																onClick={() => {
																	setSelectedBuilding(building);
																	setShowEditDialog(true);
																}}
															>
																<PenLine className="h-4 w-4" />
															</Button>
															<Button
																size="sm"
																variant="destructive"
																onClick={() => {
																	setSelectedBuilding(building);
																	setShowDeleteDialog(true);
																}}
															>
																<Trash2 className="h-4 w-4" />
															</Button>
														</>
													)}
												</TableCell>
											</TableRow>

											{isExpanded && isNetAdmin() && (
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
					</div>
				</>
			)}

			{isSysAdmin() && (
				<>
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
			)}
		</>
	);
}
