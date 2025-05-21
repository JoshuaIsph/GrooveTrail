import { NetControllerApi, NetDTO } from '@/generated-skeleton-api';
import { stateColorMap } from '@/lib';
import { formatDuration } from '@/utilities';
import { Network, PenLine, Trash2 } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
	Button,
	Card,
	CardContent,
	CardHeader,
	CardTitle,
	Tooltip,
	TooltipContent,
	TooltipProvider,
	TooltipTrigger,
} from '../ui';
import NetDeleteDialog from './NetDeleteDialog';
import { NetUDDialog } from './NetUDDialog';

export function NetDetailsPage() {
	const { id } = useParams();
	const navigate = useNavigate();
	const netControllerApi = useMemo(() => new NetControllerApi(), []);

	const [net, setNet] = useState<NetDTO | null>(null);
	const [loading, setLoading] = useState(true);

	const [showEditModal, setShowEditModal] = useState(false);
	const [showDeleteModal, setShowDeleteModal] = useState(false);

	useEffect(() => {
		const fetchNet = async () => {
			setLoading(true);
			try {
				if (!id) return;

				const res = await netControllerApi.getNetById({ id: Number(id) });
				setNet(res.data);
				console.log('net:', res.data);
			} catch (err) {
				console.error('Failed to load net', err);
			} finally {
				setLoading(false);
			}
		};

		void fetchNet();
	}, [id, netControllerApi]);

	const editAction = async (net: NetDTO) => {
		if (!net.id) return;

		try {
			const res = await netControllerApi.updateNet({ id: net.id, netDTO: net });
			setShowEditModal(false);
			setNet(res.data);
			console.log('updated:', res.data);
		} catch (error) {
			console.error('Error saving net:', error);
		}
	};

	const deleteAction = async () => {
		if (!net?.id) return;

		try {
			await netControllerApi.deleteNet({ id: net?.id });
			setShowDeleteModal(false);
			await navigate('/admin/networks');
		} catch (error) {
			console.error('Error deleting net:', error);
		}
	};

	if (loading) {
		return <div className="text-muted-foreground">Loading...</div>;
	}

	if (!net) {
		return <div className="text-red-500">Net not found.</div>;
	}

	return (
		<div className="space-y-4">
			<div className="flex items-center justify-between gap-2">
				<h2 className="flex flex-row items-center gap-2 text-xl font-semibold">
					<Network className="h-6 w-6" />
					{net.name}
				</h2>
				<div className="flex flex-row items-center gap-2">
					<Button onClick={() => setShowEditModal(true)}>
						<PenLine />
						Edit
					</Button>
					<Button
						onClick={() => setShowDeleteModal(true)}
						variant="destructive"
					>
						<Trash2 />
						Delete
					</Button>
				</div>
			</div>

			<div className="flex flex-row items-center justify-between">
				<div className="flex flex-col items-center gap-2">
					<div className="font-semibold">Default Playlist</div>
					<Card>
						<CardHeader>
							<div className="flex items-center space-x-2">
								{net.defaultPlaylist?.state && (
									<TooltipProvider>
										<Tooltip>
											<TooltipTrigger asChild>
												<span className={`h-3 w-3 rounded-sm ${stateColorMap[net.defaultPlaylist?.state]}`} />
											</TooltipTrigger>
											<TooltipContent>
												<p className="capitalize">{net.defaultPlaylist?.state.toLowerCase()}</p>
											</TooltipContent>
										</Tooltip>
									</TooltipProvider>
								)}
								<CardTitle className="text-xl">{net.defaultPlaylist?.name}</CardTitle>
							</div>
						</CardHeader>
						<CardContent>
							<p className="text-sm text-muted-foreground">{net.defaultPlaylist?.description}</p>
							<div className="mt-4 flex items-center text-sm text-muted-foreground">
								<span>{net.defaultPlaylist?.songs?.length ?? 0} songs</span>
								<span className="mx-2">•</span>
								<span>{formatDuration(net.defaultPlaylist?.songs)}</span>
							</div>
						</CardContent>
					</Card>
				</div>

				<div className="h-full w-[1px] bg-gray-200"></div>
			</div>

			<NetUDDialog
				net={net}
				isOpen={showEditModal}
				onClose={() => setShowEditModal(false)}
				editAction={editAction}
			/>

			<NetDeleteDialog
				net={net}
				isOpen={showDeleteModal}
				onClose={() => setShowDeleteModal(false)}
				deleteAction={deleteAction}
			/>
		</div>
	);
}
