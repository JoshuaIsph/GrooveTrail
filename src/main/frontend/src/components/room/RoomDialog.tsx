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
import type { ModeConfigDTO, RoomCreateDTO, RoomDTO } from '@/generated-skeleton-api';
import { Check, X } from 'lucide-react';
import React, { useEffect, useState } from 'react';
import { ModeConfigPanel } from '../modeConfig/ModeConfigPanel';

type TRoomDialogProps = {
	isOpen: boolean;
	room: RoomDTO | null;
	netId: number;
	isNewRoom: boolean;
	onClose: () => void;
	onSubmit: (room: RoomCreateDTO | RoomDTO) => Promise<void>;
	isLoading?: boolean;
};

export const RoomDialog: React.FC<TRoomDialogProps> = ({
	isOpen,
	room,
	netId,
	isNewRoom,
	onClose,
	onSubmit,
	isLoading = false,
}) => {
	const [formData, setFormData] = useState<RoomCreateDTO>({
		name: '',
		description: '',
	});

	const [modeConfig, setModeConfig] = useState<ModeConfigDTO | undefined>(undefined);

	useEffect(() => {
		if (room && !isNewRoom) {
			setFormData({
				name: room.name ?? '',
				description: room.description ?? '',
			});
			setModeConfig(room.modeConfig ?? {});
		} else {
			setFormData({ name: '', description: '' });
			setModeConfig(undefined);
		}
	}, [room, isNewRoom]);

	const handleChange =
		(field: keyof RoomCreateDTO) => (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
			setFormData({ ...formData, [field]: e.target.value });
		};

	const handleSubmit = async (e: React.FormEvent) => {
		e.preventDefault();

		const dataToSubmit = isNewRoom
			? formData
			: {
					...room,
					...formData,
					modeConfig,
				};

		await onSubmit(dataToSubmit);
	};

	const isFormValid = formData.name?.trim() !== '' && formData.description?.trim() !== '';

	return (
		<Dialog
			open={isOpen}
			onOpenChange={(isOpen) => !isOpen && onClose()}
		>
			<DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-[700px]">
				<DialogHeader>
					<DialogTitle>{isNewRoom ? 'Create New Room' : 'Edit Room'}</DialogTitle>
				</DialogHeader>

				<form
					id="room-form"
					onSubmit={(e) => {
						e.preventDefault();
						void handleSubmit(e);
					}}
					className="space-y-4"
				>
					<div className="space-y-1">
						<Label htmlFor="name">Name</Label>
						<Input
							id="name"
							required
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

					{!isNewRoom && modeConfig !== undefined && (
						<ModeConfigPanel
							modeConfig={modeConfig ?? {}}
							netId={netId}
							onSave={(modeConfig: ModeConfigDTO) => void setModeConfig(modeConfig)}
						/>
					)}
				</form>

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
						form="room-form"
						type="submit"
						disabled={isLoading || !isFormValid}
					>
						<Check />
						{isNewRoom ? (isLoading ? 'Creating...' : 'Create') : isLoading ? 'Saving...' : 'Save'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
};
