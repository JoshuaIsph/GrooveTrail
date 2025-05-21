'use client';

import {
	Button,
	Dialog,
	DialogClose,
	DialogContent,
	DialogDescription,
	DialogFooter,
	DialogHeader,
	DialogTitle,
} from '@/components/ui';
import type { ClusterDTO } from '@/generated-skeleton-api';
import { Check, X } from 'lucide-react';
import type React from 'react';
import { ClusterForm } from './ClusterForm';

type TClusterDialogProps = {
	visible: boolean;
	cluster: ClusterDTO | null;
	netId: number;
	isNewCluster: boolean;
	onHide: () => void;
	onSubmit: (cluster: ClusterDTO) => Promise<void>;
	isLoading?: boolean;
};

export const ClusterDialog: React.FC<TClusterDialogProps> = ({
	visible,
	cluster,
	netId,
	isNewCluster,
	onHide,
	onSubmit,
	isLoading = false,
}) => {
	return (
		<Dialog
			open={visible}
			onOpenChange={(isOpen) => !isOpen && onHide()}
		>
			<DialogContent className="sm:max-w-[600px]">
				<DialogHeader>
					<DialogTitle>{isNewCluster ? 'Create New Cluster' : 'Edit Cluster'}</DialogTitle>
					<DialogDescription>
						{isNewCluster ? 'Add a new cluster to the network' : 'Update the cluster information'}
					</DialogDescription>
				</DialogHeader>
				{(cluster ?? isNewCluster) && (
					<ClusterForm
						cluster={cluster ?? {}}
						netId={netId}
						onSubmit={onSubmit}
						isLoading={isLoading}
					/>
				)}
				<DialogFooter>
					<DialogClose asChild>
						<Button
							type="button"
							variant="outline"
						>
							<X className="mr-2 h-4 w-4" />
							Cancel
						</Button>
					</DialogClose>
					<Button
						form="cluster-form"
						type="submit"
						disabled={isLoading}
					>
						<Check className="mr-2 h-4 w-4" />
						{isNewCluster ? 'Create' : 'Save'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
};
