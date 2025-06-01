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
import { NetDTO } from '@/generated-skeleton-api';
import { Trash2, X } from 'lucide-react';

type TDeleteConfirmationModalProps = {
	net: NetDTO;
	isOpen: boolean;
	onClose: () => void;
	deleteAction: () => Promise<void>;
	isLoading?: boolean;
};

export default function NetDeleteDialog({
	net,
	isOpen,
	onClose,
	deleteAction,
	isLoading = false,
}: TDeleteConfirmationModalProps) {
	return (
		<AlertDialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<AlertDialogContent>
				<AlertDialogHeader>
					<AlertDialogTitle>Are you sure?</AlertDialogTitle>
					<AlertDialogDescription>
						This will permanently delete the net &quot;{net.name}&quot; and cannot be undone.
					</AlertDialogDescription>
				</AlertDialogHeader>
				<AlertDialogFooter>
					<AlertDialogCancel>
						<X />
						Cancel
					</AlertDialogCancel>
					<AlertDialogAction
						onClick={() => {
							void deleteAction();
						}}
						className="bg-destructive text-destructive-foreground"
					>
						<Trash2 />
						{isLoading ? 'Deleting...' : 'Delete'}
					</AlertDialogAction>
				</AlertDialogFooter>
			</AlertDialogContent>
		</AlertDialog>
	);
}
