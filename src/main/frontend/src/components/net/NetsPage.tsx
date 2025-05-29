import { useUser } from '@/Contexts';
import { NetControllerApi, NetCreateDTO, NetDTO } from '@/generated-skeleton-api';
import { Plus } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { Button } from '../ui';
import { NetCrumb } from './NetCrumb';
import { NetUDDialog } from './NetUDDialog';

export function NetsPage() {
	const netControllerApi = useMemo(() => new NetControllerApi(), []);
	const { isSysAdmin } = useUser();

	const [nets, setNets] = useState<NetDTO[]>([]);
	const [loading, setLoading] = useState(true);
	const [showCreateModal, setShowCreateModal] = useState(false);

	const reloadNets = useCallback(async () => {
		setLoading(true);
		try {
			const res = await netControllerApi.getAllNets();
			setNets(res.data);
		} catch (error: any) {
			console.error('Error fetching nets:', error);
		} finally {
			setLoading(false);
		}
	}, [netControllerApi]);

	useEffect(() => {
		void reloadNets();
	}, [reloadNets]);

	const createAction = async (newNet: NetCreateDTO) => {
		try {
			await netControllerApi.createNet({ netCreateDTO: newNet });
			setShowCreateModal(false);
			await reloadNets();
		} catch (error) {
			console.error('Error saving net:', error);
		}
	};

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

			<NetUDDialog
				isOpen={showCreateModal}
				onClose={() => setShowCreateModal(false)}
				createAction={createAction}
			/>
		</>
	);
}
