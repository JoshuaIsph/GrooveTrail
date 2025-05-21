'use client';

import {
	AlertDialog,
	AlertDialogAction,
	AlertDialogCancel,
	AlertDialogContent,
	AlertDialogDescription,
	AlertDialogFooter,
	AlertDialogHeader,
	AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import { SensorStationDTO } from '@/generated-skeleton-api';
import { Trash2, X } from 'lucide-react';

type TSensorStationDeleteDialogProps = {
	station: SensorStationDTO | null;
	isOpen: boolean;
	onClose: () => void;
	deleteAction: () => Promise<void>;
	isLoading?: boolean;
};

export function SensorStationDeleteDialog({
	station,
	isOpen,
	onClose,
	deleteAction,
	isLoading = false,
}: TSensorStationDeleteDialogProps) {
	return (
		<AlertDialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<AlertDialogContent>
				<AlertDialogHeader>
					<AlertDialogTitle>Delete Sensor?</AlertDialogTitle>
					<AlertDialogDescription>Remove sensor “{station?.macAddress}” from this Raspberry.</AlertDialogDescription>
				</AlertDialogHeader>
				<AlertDialogFooter>
					<AlertDialogCancel>
						<X /> Cancel
					</AlertDialogCancel>
					<AlertDialogAction
						onClick={() => void deleteAction()}
						className="bg-destructive text-destructive-foreground"
						disabled={isLoading}
					>
						<Trash2 /> Delete
					</AlertDialogAction>
				</AlertDialogFooter>
			</AlertDialogContent>
		</AlertDialog>
	);
}
