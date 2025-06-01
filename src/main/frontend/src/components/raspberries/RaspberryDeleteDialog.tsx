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
import { RaspberryDTO } from '@/generated-skeleton-api';
import { Trash2, X } from 'lucide-react';

type TRaspberryDeleteDialogProps = {
	raspberry: RaspberryDTO | null;
	isOpen: boolean;
	onClose: () => void;
	deleteAction: () => Promise<void>;
	isLoading?: boolean;
};

export function RaspberryDeleteDialog({
	raspberry,
	isOpen,
	onClose,
	deleteAction,
	isLoading = false,
}: TRaspberryDeleteDialogProps) {
	return (
		<AlertDialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<AlertDialogContent>
				<AlertDialogHeader>
					<AlertDialogTitle>Delete Raspberry?</AlertDialogTitle>
					<AlertDialogDescription>
						This will remove <strong>{raspberry?.ipAddress}</strong> from the cluster.
					</AlertDialogDescription>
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
						<Trash2 /> {isLoading ? 'Deleting...' : 'Delete'}
					</AlertDialogAction>
				</AlertDialogFooter>
			</AlertDialogContent>
		</AlertDialog>
	);
}
