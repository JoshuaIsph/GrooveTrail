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
import { ClusterDTO } from '@/generated-skeleton-api';
import { Trash2, X } from 'lucide-react';

type TClusterDeleteDialogProps = {
	cluster: ClusterDTO | null;
	isOpen: boolean;
	onClose: () => void;
	deleteAction: () => Promise<void>;
	isLoading?: boolean;
};

export function ClusterDeleteDialog({
	cluster,
	isOpen,
	onClose,
	deleteAction,
	isLoading = false,
}: TClusterDeleteDialogProps) {
	return (
		<AlertDialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<AlertDialogContent>
				<AlertDialogHeader>
					<AlertDialogTitle>Delete Cluster?</AlertDialogTitle>
					<AlertDialogDescription>
						This will permanently delete “{cluster?.name}” from this network.
					</AlertDialogDescription>
				</AlertDialogHeader>
				<AlertDialogFooter>
					<AlertDialogCancel>
						<X /> Cancel
					</AlertDialogCancel>
					<AlertDialogAction
						className="bg-destructive text-destructive-foreground"
						onClick={() => void deleteAction()}
						disabled={isLoading}
					>
						<Trash2 /> Delete
					</AlertDialogAction>
				</AlertDialogFooter>
			</AlertDialogContent>
		</AlertDialog>
	);
}
