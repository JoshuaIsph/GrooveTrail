import { Header, PlaylistPage, RoomPage, Tabs, TabsContent, TabsList, TabsTrigger } from '@/components';
import { ClusterPage } from '@/components/cluster/ClusterPage';
import { useUser } from '@/Contexts';

export function DashboardPage() {
	const { getCurrentUser, isNetAdmin } = useUser();
	const user = getCurrentUser();
	console.log(user);

	return (
		<div className="min-h-screen bg-background">
			<Header
				user={user}
				isNetAdmin={isNetAdmin()}
			/>

			<main className="container mx-auto px-4 py-6 sm:px-6 lg:px-8">
				<Tabs
					defaultValue="playlists"
					className="w-full"
				>
					<TabsList className="mb-8 grid w-full grid-cols-3">
						<TabsTrigger value="playlists">Playlists</TabsTrigger>
						<TabsTrigger value="clusters">Clusters</TabsTrigger>
						<TabsTrigger value="rooms">Rooms</TabsTrigger>
					</TabsList>

					<TabsContent value="playlists">
						<PlaylistPage />
					</TabsContent>

					<TabsContent value="clusters">
						<ClusterPage />
					</TabsContent>

					<TabsContent value="rooms">
						<RoomPage />
					</TabsContent>
				</Tabs>
			</main>
		</div>
	);
}
