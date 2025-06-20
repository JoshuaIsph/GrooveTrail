import { type NotificationDTO } from '@/generated-skeleton-api';

export type TSSEMessage = {
	event: string;
	data: string;
};

export function parseSSEChunk(chunk: string): TSSEMessage[] {
	const messages: TSSEMessage[] = [];
	const events = chunk.split('\n\n');

	for (const rawEvent of events) {
		const lines = rawEvent.trim().split('\n');
		if (!lines.length) continue;

		let event = 'message';
		let data = '';

		for (const line of lines) {
			if (line.startsWith('event:')) {
				event = line.replace(/^event:\s*/, '').trim();
			} else if (line.startsWith('data:')) {
				data += line.replace(/^data:\s*/, '').trim();
			}
		}

		if (data) {
			messages.push({ event, data });
		}
	}

	return messages;
}

export function isNotificationDTO(obj: unknown): obj is NotificationDTO {
	const isValid =
		typeof obj === 'object' && obj !== null && 'id' in obj && 'refetchEntityType' in obj && 'refetchActionType' in obj;

	if (!isValid) {
		console.warn('[SSE] isNotificationDTO check failed:', obj);
	}

	return isValid;
}
