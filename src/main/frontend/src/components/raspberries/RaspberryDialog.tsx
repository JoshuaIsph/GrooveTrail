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
} from '@/components/ui';
import { RaspberryCreateDTO, RaspberryDTO } from '@/generated-skeleton-api';
import { Check, X } from 'lucide-react';
import { useEffect, useState } from 'react';

type TRaspberryDialogProps = {
	isOpen: boolean;
	raspberry: RaspberryDTO | null;
	isNew: boolean;
	onClose: () => void;
	onSubmit: (dto: RaspberryCreateDTO | RaspberryDTO) => Promise<void>;
	isLoading?: boolean;
};

export function RaspberryDialog({
	isOpen,
	raspberry,
	isNew,
	onClose,
	onSubmit,
	isLoading = false,
}: TRaspberryDialogProps) {
	const [form, setForm] = useState<RaspberryCreateDTO>({
		address: '',
	});

	useEffect(() => {
		if (raspberry && !isNew) {
			setForm({ address: raspberry.ipAddress ?? '' });
		} else {
			setForm({ address: '' });
		}
	}, [raspberry, isNew]);

	const handleSubmit = () => {
		if (isNew) {
			void onSubmit(form);
		} else if (raspberry) {
			void onSubmit({ ...raspberry, ipAddress: form.address });
		}
	};

	const isFormValid = form.address?.trim() !== '';

	return (
		<Dialog
			open={isOpen}
			onOpenChange={(o) => !o && onClose()}
		>
			<DialogContent className="sm:max-w-[400px]">
				<DialogHeader>
					<DialogTitle>{isNew ? 'Add Raspberry' : 'Edit Raspberry'}</DialogTitle>
				</DialogHeader>

				<div className="space-y-4">
					<div className="space-y-1">
						<Label htmlFor="rasp-ip">IP Address</Label>
						<Input
							id="rasp-ip"
							value={form.address}
							onChange={(e) => setForm({ address: e.target.value })}
						/>
					</div>
				</div>

				<DialogFooter>
					<DialogClose asChild>
						<Button
							variant="outline"
							type="button"
						>
							<X /> Cancel
						</Button>
					</DialogClose>
					<Button
						onClick={handleSubmit}
						disabled={isLoading || !isFormValid}
						type="button"
					>
						<Check /> {isNew ? (isLoading ? 'Adding...' : 'Add') : isLoading ? 'Updating...' : 'Update'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
