import { userHttp } from './httpService';
import { createAlert, getAlertsByUserAndInterval } from './alertService';

jest.mock('./httpService', () => ({
    userHttp: {
        get: jest.fn(),
        post: jest.fn()
    }
}));

describe('alertService', () => {
    afterEach(() => jest.clearAllMocks());

    describe('createAlert', () => {
        it('should return data when creation', async () => {
            const mockResponseId = 101;
            userHttp.post.mockResolvedValue({ status: 201, data: mockResponseId });

            const productId = 5;
            const userId = 10;
            const fromDate = '2026-01-01';
            const toDate = '2026-01-05';

            const response = await createAlert(productId, userId, fromDate, toDate);

            expect(userHttp.post).toHaveBeenCalledWith('/alerts', {
                productId,
                userId,
                from: fromDate,
                to: toDate
            }, { withCredentials: true });

            expect(response).toBe(mockResponseId);
        });

        it('should throw error when not 201', async () => {
            userHttp.post.mockResolvedValue({
                status: 400,
                data: { message: 'Invalid Date' }
            });

            await expect(createAlert(1, 1, '2026-01-01', '2026-01-02'))
                .rejects.toThrow('Invalid Date');
        });

        it('should throw default error', async () => {
            userHttp.post.mockResolvedValue({ status: 500, data: {} });

            await expect(createAlert(1, 1, '2026-01-01', '2026-01-02'))
                .rejects.toThrow('Error subscribing alert.');
        });
    });

    describe('getAlertsByUserAndInterval', () => {
        it('should return alerts', async () => {
            const mockAlerts = [{ id: 1, productId: 5 }];
            userHttp.get.mockResolvedValue({ status: 200, data: mockAlerts });

            const userId = 10;
            const from = '2026-01-01';
            const to = '2026-01-31';

            const response = await getAlertsByUserAndInterval(userId, from, to);

            expect(userHttp.get).toHaveBeenCalledWith(
                `/alerts/byUserAndInterval?userId=${userId}&fromDate=${from}&toDate=${to}`,
                { withCredentials: true }
            );

            expect(response).toEqual(mockAlerts);
        });

        it('should throw error on not 200', async () => {
            userHttp.get.mockResolvedValue({
                status: 404,
                data: { message: 'No alerts found' }
            });

            await expect(getAlertsByUserAndInterval(1, '2026-01-01', '2026-01-02'))
                .rejects.toThrow('No alerts found');
        });

        it('should throw default error message', async () => {
            userHttp.get.mockResolvedValue({ status: 500, data: {} });

            await expect(getAlertsByUserAndInterval(1, '2026-01-01', '2026-01-02'))
                .rejects.toThrow('Error retrieving alerts.');
        });
    });
});