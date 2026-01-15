import AppRoutes from './routes/AppRoutes';
import {QueryClient, QueryClientProvider} from "@tanstack/react-query";
import {AuthProvider} from "./components/AuthProvider";

const queryClient = new QueryClient()

function App() {
    return (
        <QueryClientProvider client={queryClient}>
            <AuthProvider>
                <AppRoutes/>
            </AuthProvider>
        </QueryClientProvider>
    );
}

export default App;