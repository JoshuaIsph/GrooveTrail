import { useUser } from '@/Contexts';
import { NetControllerApi, NetCreateDTO, NetDTO } from '@/generated-skeleton-api';
import { registerRefetchHandler } from '@/utilities';
import { Plus } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';
import { Button } from '../ui';
import { NetCrumb } from './NetCrumb';
import { NetDialog } from './NetDialog';

export function NetsPage() {
	const netControllerApi = useMemo(() => new NetControllerApi(), []);
	const { isSysAdmin } = useUser();

	const [nets, setNets] = useState<NetDTO[]>([]);
	const [loading, setLoading] = useState(true);
	const [dialogLoading, setDialogLoading] = useState(false);
	const [showCreateModal, setShowCreateModal] = useState(false);

	const reloadNets = useCallback(async () => {
		setLoading(true);
		try {
			const res = await netControllerApi.getAllNets();
			setNets(res.data);
		} catch (error: any) {
			console.error('Error fetching nets:', error);
			toast.error('Error fetching nets');
		} finally {
			setLoading(false);
		}
	}, [netControllerApi]);

	useEffect(() => {
		void reloadNets();
	}, [reloadNets]);

	const createAction = async (newNet: NetCreateDTO) => {
		try {
			setDialogLoading(true);
			await netControllerApi.createNet({ netCreateDTO: newNet });
			setShowCreateModal(false);
			await reloadNets();
			toast.success('Net created successfully');
		} catch (error) {
			console.error('Error saving net:', error);
			toast.error('Error saving net');
		} finally {
			setDialogLoading(false);
		}
	};

	useEffect(() => {
		const unregisterNets = registerRefetchHandler('NET', () => {
			void reloadNets();
		});

		return () => {
			unregisterNets();
		};
	}, [reloadNets]);

	if (loading) {
		return (
			<div className="flex h-full items-center justify-center">
				<p className="text-muted-foreground">Loading Nets...</p>
			</div>
		);
	}

	return (
		<>
			{isSysAdmin() && (
				<div className="mb-4 flex items-center">
					<Button
						className="w-fit"
						onClick={() => setShowCreateModal(true)}
					>
						<Plus />
						Create New Net
					</Button>
				</div>
			)}

			<div>
				{!nets ||
					(nets.length === 0 && (
						<div className="flex h-full items-center justify-center">
							<p className="text-muted-foreground">No nets available.</p>
						</div>
					))}
				<div className="grid gap-4 sm:grid-cols-3 lg:grid-cols-4">
					{nets.map((net) => (
						<NetCrumb
							key={net.id}
							net={net}
						/>
					))}
				</div>
			</div>

			<NetDialog
				isOpen={showCreateModal}
				onClose={() => setShowCreateModal(false)}
				createAction={createAction}
				isLoading={dialogLoading}
			/>
		</>
	);
}
