'use client';

import {
	Button,
	Dialog,
	DialogContent,
	DialogDescription,
	DialogFooter,
	DialogHeader,
	DialogTitle,
} from '@/components/ui';
import type { ClusterDTO } from '@/generated-skeleton-api';
import { Trash2, X } from 'lucide-react';
import type React from 'react';

type TClusterDeleteDialogProps = {
	visible: boolean;
	onHide: () => void;
	onDelete: () => Promise<void>;
	cluster: ClusterDTO | null;
	isLoading?: boolean;
};

export const ClusterDeleteDialog: React.FC<TClusterDeleteDialogProps> = ({
	visible,
	onHide,
	onDelete,
	cluster,
	isLoading = false,
}) => {
	return (
		<Dialog
			open={visible}
			onOpenChange={(isOpen) => !isOpen && onHide()}
		>
			<DialogContent>
				<DialogHeader>
					<DialogTitle>Delete Cluster</DialogTitle>
					<DialogDescription>
						This action cannot be undone. This will permanently delete the cluster and remove all raspberry assignments.
					</DialogDescription>
				</DialogHeader>

				<div>
					Are you sure you want to <span className="font-semibold">permanently delete</span> the cluster{' '}
					<span className="font-medium">{cluster?.name}</span>?
				</div>

				<DialogFooter>
					<Button
						onClick={onHide}
						variant="outline"
					>
						<X className="mr-2 h-4 w-4" />
						Cancel
					</Button>
					<Button
						onClick={void onDelete}
						autoFocus
						variant="destructive"
						disabled={isLoading}
					>
						<Trash2 className="mr-2 h-4 w-4" />
						{isLoading ? 'Deleting...' : 'Delete'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
};
