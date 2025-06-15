import { Button, Input, Label, Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui';
import {
	NotificationControllerApi,
	NotificationDTO,
	NotificationDTORefetchActionTypeEnum,
	NotificationDTORefetchEntityTypeEnum,
} from '@/generated-skeleton-api';
import { onSSEEvent } from '@/utilities';
import Fuse from 'fuse.js';
import { Eye, EyeOff, Trash2 } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';

export function NotificationsPage() {
	const notificationApi = useMemo(() => new NotificationControllerApi(), []);

	const [notifications, setNotifications] = useState<NotificationDTO[]>([]);
	const [searchTerm, setSearchTerm] = useState('');
	const [readFilter, setReadFilter] = useState<'all' | 'read' | 'unread'>('all');
	const [actionFilter, setActionFilter] = useState<NotificationDTORefetchActionTypeEnum | 'ALL'>('ALL');
	const [entityFilter, setEntityFilter] = useState<NotificationDTORefetchEntityTypeEnum | 'ALL'>('ALL');

	const loadNotifications = useCallback(async () => {
		try {
			const res = await notificationApi.getNotifications();
			const sorted = res.data.sort(
				(a, b) => new Date(b.timestamp ?? 0).getTime() - new Date(a.timestamp ?? 0).getTime()
			);
			setNotifications(sorted);
		} catch (err) {
			console.error('Failed to fetch notifications', err);
			toast.error('Failed to fetch notifications');
		}
	}, [notificationApi]);

	useEffect(() => {
		void loadNotifications();
	}, [loadNotifications]);

	useEffect(() => {
		const unsubscribe = onSSEEvent('notification', () => {
			void loadNotifications();
		});
		return unsubscribe;
	}, [loadNotifications]);

	const toggleRead = async (id: number) => {
		try {
			await notificationApi.toggleNotificationReadById({ id });
			await loadNotifications();
		} catch (err) {
			console.error('Failed to toggle read', err);
			toast.error('Failed to update notification');
		}
	};

	const deleteNotification = async (id: number) => {
		try {
			await notificationApi.deleteNotification({ id });
			await loadNotifications();
		} catch (err) {
			console.error('Failed to delete notification', err);
			toast.error('Failed to delete notification');
		}
	};

	const filteredNotifications = useMemo(() => {
		let results = notifications;

		if (searchTerm.trim()) {
			const fuse = new Fuse(notifications, {
				keys: ['content', 'refetchActionType', 'refetchEntityType'],
				threshold: 0.4,
			});
			results = fuse.search(searchTerm).map((res) => res.item);
		}

		return results.filter((n) => {
			const matchesRead =
				// eslint-disable-next-line @typescript-eslint/prefer-nullish-coalescing
				readFilter === 'all' || (readFilter === 'read' && n.read) || (readFilter === 'unread' && !n.read);
			const matchesAction = actionFilter === 'ALL' || n.refetchActionType === actionFilter;
			const matchesEntity = entityFilter === 'ALL' || n.refetchEntityType === entityFilter;

			return matchesRead && matchesAction && matchesEntity;
		});
	}, [notifications, searchTerm, readFilter, actionFilter, entityFilter]);

	return (
		<div className="space-y-4">
			<div className="flex flex-nowrap gap-4 max-md:flex-wrap">
				<div className="flex w-full flex-col gap-1">
					<Label>Search</Label>
					<Input
						value={searchTerm}
						onChange={(e) => setSearchTerm(e.target.value)}
						placeholder="Search content"
					/>
				</div>

				<div className="flex flex-col gap-1 max-md:flex-1">
					<Label>Status</Label>
					<Select
						value={readFilter}
						onValueChange={(val) => setReadFilter(val as typeof readFilter)}
					>
						<SelectTrigger className="w-full">
							<SelectValue placeholder="All" />
						</SelectTrigger>
						<SelectContent>
							<SelectItem value="all">All</SelectItem>
							<SelectItem value="read">Read</SelectItem>
							<SelectItem value="unread">Unread</SelectItem>
						</SelectContent>
					</Select>
				</div>

				<div className="flex flex-col gap-1 max-md:flex-1">
					<Label>Action</Label>
					<Select
						value={actionFilter}
						onValueChange={(val) => setActionFilter(val as typeof actionFilter)}
					>
						<SelectTrigger className="w-full">
							<SelectValue placeholder="All" />
						</SelectTrigger>
						<SelectContent>
							<SelectItem value="ALL">All</SelectItem>
							{Object.values(NotificationDTORefetchActionTypeEnum).map((action) => (
								<SelectItem
									key={action}
									value={action}
								>
									<span className="capitalize">{action.toLowerCase()}</span>
								</SelectItem>
							))}
						</SelectContent>
					</Select>
				</div>

				<div className="flex flex-col gap-1 max-md:flex-1">
					<Label>Entity</Label>
					<Select
						value={entityFilter}
						onValueChange={(val) => setEntityFilter(val as typeof entityFilter)}
					>
						<SelectTrigger className="w-full">
							<SelectValue placeholder="All" />
						</SelectTrigger>
						<SelectContent>
							<SelectItem value="ALL">All</SelectItem>
							{Object.values(NotificationDTORefetchEntityTypeEnum).map((entity) => (
								<SelectItem
									key={entity}
									value={entity}
								>
									<span className="capitalize">{entity.toLowerCase()}</span>
								</SelectItem>
							))}
						</SelectContent>
					</Select>
				</div>
			</div>

			{filteredNotifications.length === 0 ? (
				<p className="py-4 text-center text-muted-foreground">No notifications</p>
			) : (
				<div className="space-y-4">
					{filteredNotifications.map((n) => (
						<div
							key={n.id}
							className={`flex items-start justify-between rounded-lg border p-4 shadow-sm transition-colors ${
								n.read ? 'bg-muted text-muted-foreground' : 'bg-background'
							}`}
						>
							<div className="space-y-1 pr-4">
								<p className="font-medium">{n.content ?? 'No content'}</p>
								<p className="text-xs italic text-muted-foreground">
									{n.refetchActionType} – {n.refetchEntityType}
								</p>
								<p className="text-xs text-muted-foreground">{new Date(n.timestamp ?? '').toLocaleString()}</p>
							</div>
							<div className="flex flex-col items-center gap-2">
								<Button
									size="sm"
									variant="outline"
									onClick={() => void toggleRead(n.id!)}
									title={n.read ? 'Mark as Unread' : 'Mark as Read'}
								>
									{n.read ? <Eye className="h-4 w-4" /> : <EyeOff className="h-4 w-4" />}
								</Button>
								<Button
									size="sm"
									variant="destructive"
									onClick={() => void deleteNotification(n.id!)}
									title="Delete notification"
								>
									<Trash2 className="h-4 w-4" />
								</Button>
							</div>
						</div>
					))}
				</div>
			)}
		</div>
	);
}
