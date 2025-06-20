import {
	NotificationDTO,
	NotificationDTORefetchActionTypeEnum,
	NotificationDTORefetchEntityTypeEnum,
	PlaybackStateDTO,
} from '@/generated-skeleton-api';
import { toast } from 'sonner';

type TRefetchHandler = (id: number, action: keyof typeof NotificationDTORefetchActionTypeEnum) => void;

const refetchMap = new Map<keyof typeof NotificationDTORefetchEntityTypeEnum, Set<TRefetchHandler>>();

/**
 * Register a handler for a given entity type.
 * Returns an `unregister()` function.
 */
export function registerRefetchHandler(
	entity: keyof typeof NotificationDTORefetchEntityTypeEnum,
	handler: TRefetchHandler
): () => void {
	if (!refetchMap.has(entity)) {
		refetchMap.set(entity, new Set());
	}
	refetchMap.get(entity)!.add(handler);

	// Return the unregister function
	return () => {
		refetchMap.get(entity)?.delete(handler);
		if (refetchMap.get(entity)?.size === 0) {
			refetchMap.delete(entity);
		}
	};
}

/**
 * Call all registered handlers for a given notification.
 */
export function handleNotificationRefetch(notification: NotificationDTO) {
	const { refetchEntityType, refetchEntityId, refetchActionType } = notification;
	if (!refetchEntityType || refetchEntityId == null || !refetchActionType) return;

	const handlers = refetchMap.get(refetchEntityType);
	if (!handlers) return;

	handlers.forEach((handler) => {
		try {
			handler(refetchEntityId, refetchActionType);
		} catch (err) {
			console.error(`Error in refetch handler for ${refetchEntityType}`, err);
		}
	});
}

type TSSEEvents = {
	notification: NotificationDTO;
	playback: PlaybackStateDTO;
};

type TEventCallback<T> = (payload: T) => void;

const listeners: {
	[K in keyof TSSEEvents]?: Set<TEventCallback<TSSEEvents[K]>>;
} = {};

export function onSSEEvent<K extends keyof TSSEEvents>(event: K, callback: TEventCallback<TSSEEvents[K]>) {
	if (!listeners[event]) {
		listeners[event] = new Set();
	}
	listeners[event]!.add(callback);

	return () => {
		listeners[event]!.delete(callback);
	};
}

export function emitSSEEvent<K extends keyof TSSEEvents>(event: K, payload: TSSEEvents[K]) {
	listeners[event]?.forEach((cb) => cb(payload));
}

export function showNotificationToast(notification: NotificationDTO) {
	switch (notification.refetchActionType) {
		case 'CREATE':
			toast.success(notification.content);
			break;
		case 'UPDATE':
			toast.warning(notification.content);
			break;
		case 'DELETE':
			toast.error(notification.content);
			break;
		default:
			toast(notification.content); // fallback
			break;
	}
}
