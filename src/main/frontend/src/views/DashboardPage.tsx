import { Header, PlaybackPage, PlaylistPage } from '@/components';
import { NotificationsPage } from '@/components/notifications/NotificationsPage';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { useUser } from '@/Contexts';

export function DashboardPage() {
	const { getCurrentUser, isNetAdmin, isSysAdmin } = useUser();
	const user = getCurrentUser();

	return (
		<div className="min-h-screen bg-background">
			<Header
				user={user}
				isNetAdmin={isNetAdmin()}
				isSysAdmin={isSysAdmin()}
			/>

			<main className="container mx-auto px-4 py-6 sm:px-6 lg:px-8">
				<Tabs
					defaultValue="playlists"
					className="w-full"
				>
					<TabsList className="mb-8 grid w-full grid-cols-2 md:grid-cols-3">
						<TabsTrigger value="playlists">Playlists</TabsTrigger>
						<TabsTrigger value="playback">Playback</TabsTrigger>
						<TabsTrigger value="notifications">Notifications</TabsTrigger>
					</TabsList>

					<TabsContent value="playlists">
						<PlaylistPage />
					</TabsContent>

					<TabsContent value="playback">
						<PlaybackPage />
					</TabsContent>
					<TabsContent value="notifications">
						<NotificationsPage />
					</TabsContent>
				</Tabs>
			</main>
		</div>
	);
}
