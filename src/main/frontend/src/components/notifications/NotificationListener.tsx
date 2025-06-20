import { API_BASE_URL } from '@/config';
import { useUser } from '@/Contexts';
import { PlaybackStateDTO, type NotificationDTO } from '@/generated-skeleton-api';
import { emitSSEEvent, handleNotificationRefetch, showNotificationToast } from '@/utilities';
import { Event, EventSourcePolyfill } from 'event-source-polyfill';
import { useEffect } from 'react';

let sseConnection: EventSourcePolyfill | null = null;

export const NotificationListener = () => {
	const { isAuthenticated } = useUser();

	useEffect(() => {
		if (!isAuthenticated) {
			console.warn('[SSE] Not authenticated, skipping SSE connection');
			return;
		}

		const eventSource = new EventSourcePolyfill(`${API_BASE_URL}/api/stream`, {
			withCredentials: true,
		});

		sseConnection = eventSource;

		eventSource.addEventListener('init', (event: Event) => {
			const message = event as MessageEvent;
			console.info('[SSE] Connection initialized:', message.data);
		});

		eventSource.addEventListener('notification', (event) => {
			const message = event as MessageEvent;
			console.info('[SSE] Received notification event:', message.data);

			try {
				if (typeof message.data === 'string') {
					const parsed = JSON.parse(message.data) as unknown;
					console.debug('[SSE] Parsed notification:', parsed);

					if (isNotificationDTO(parsed)) {
						showNotificationToast(parsed);
						handleNotificationRefetch(parsed);

						emitSSEEvent('notification', parsed);
					} else {
						console.warn('[SSE] Invalid NotificationDTO shape:', parsed);
					}
				}
			} catch (err) {
				console.error('[SSE] Error parsing notification:', err);
			}
		});

		eventSource.addEventListener('playback', (event) => {
			const message = event as MessageEvent;
			console.info('[SSE] Received playback event:', message.data);

			try {
				if (typeof message.data === 'string') {
					const parsed = JSON.parse(message.data) as unknown;
					console.debug('[SSE] Parsed playback data:', parsed);

					if (isPlaybackStateDTO(parsed)) {
						emitSSEEvent('playback', parsed);
					} else {
						console.warn('[SSE] Invalid PlaybackStateDTO shape:', parsed);
					}
				}
			} catch (err) {
				console.error('[SSE] Error parsing playback event:', err);
			}
		});

		eventSource.onerror = (err) => {
			console.error('[SSE] Connection error:', err);
		};

		return () => {
			eventSource.close();
			sseConnection = null;
			console.info('[SSE] Connection closed');
		};
	}, [isAuthenticated]);

	return null;
};

export function closeNotificationStream() {
	if (sseConnection) {
		sseConnection.close();
		console.info('[SSE] Connection manually closed');
		sseConnection = null;
	}
}

function isNotificationDTO(obj: unknown): obj is NotificationDTO {
	return (
		typeof obj === 'object' && obj !== null && 'id' in obj && 'refetchEntityType' in obj && 'refetchActionType' in obj
	);
}

function isPlaybackStateDTO(obj: unknown): obj is PlaybackStateDTO {
	return (
		typeof obj === 'object' && obj !== null && 'targetId' in obj && 'playType' in obj && 'playbackActionType' in obj
	);
}
