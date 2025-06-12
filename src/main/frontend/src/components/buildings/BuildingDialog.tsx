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
	Textarea,
} from '@/components/ui';
import type { BuildingCreateDTO, BuildingDTO } from '@/generated-skeleton-api';
import { Check, X } from 'lucide-react';
import type React from 'react';
import { useEffect, useState } from 'react';

type TBuildingDialogProps = {
	isOpen: boolean;
	building: BuildingDTO | null;
	isNewBuilding: boolean;
	onClose: () => void;
	onSubmit: (building: BuildingCreateDTO | BuildingDTO) => Promise<void>;
	isLoading?: boolean;
};

export const BuildingDialog: React.FC<TBuildingDialogProps> = ({
	isOpen,
	building,
	isNewBuilding,
	onClose,
	onSubmit,
	isLoading = false,
}) => {
	const [formData, setFormData] = useState<BuildingCreateDTO>({
		name: '',
		description: '',
		address: '',
	});

	useEffect(() => {
		if (building && !isNewBuilding) {
			setFormData({
				name: building.name ?? '',
				description: building.description ?? '',
				address: building.address ?? '',
			});
		} else {
			setFormData({ name: '', description: '', address: '' });
		}
	}, [building, isNewBuilding]);

	const handleChange =
		(field: keyof BuildingCreateDTO) => (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
			setFormData({ ...formData, [field]: e.target.value });
		};

	const handleSubmit = async () => {
		if (isNewBuilding) {
			await onSubmit(formData);
		} else if (building) {
			await onSubmit({ ...building, ...formData });
		}
	};

	const isFormValid =
		formData.name?.trim() !== '' && formData.description?.trim() !== '' && formData.address?.trim() !== '';

	return (
		<Dialog
			open={isOpen}
			onOpenChange={(isOpen) => !isOpen && onClose()}
		>
			<DialogContent className="sm:max-w-[600px]">
				<DialogHeader>
					<DialogTitle>{isNewBuilding ? 'Create New' : 'Edit'} Building</DialogTitle>
				</DialogHeader>

				<div className="space-y-4">
					<div className="space-y-1">
						<Label htmlFor="name">Name</Label>
						<Input
							id="name"
							value={formData.name}
							onChange={handleChange('name')}
						/>
					</div>
					<div className="space-y-1">
						<Label htmlFor="description">Description</Label>
						<Textarea
							id="description"
							value={formData.description}
							onChange={handleChange('description')}
						/>
					</div>
					<div className="space-y-1">
						<Label htmlFor="address">Address</Label>
						<Input
							id="address"
							value={formData.address}
							onChange={handleChange('address')}
						/>
					</div>
				</div>

				<DialogFooter>
					<DialogClose asChild>
						<Button
							type="button"
							variant="outline"
						>
							<X />
							Cancel
						</Button>
					</DialogClose>
					<Button
						onClick={() => void handleSubmit()}
						disabled={isLoading || !isFormValid}
					>
						<Check />
						{isNewBuilding ? (isLoading ? 'Creating...' : 'Create') : isLoading ? 'Saving...' : 'Save'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
};
