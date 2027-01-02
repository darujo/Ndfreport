angular.module('ndflService').controller('orderStatusController', function ($scope, $http, $location) {
        const constPatchOrder = window.location.origin + '/order-service/order';

        $scope.statusOption = function (status) {
            // console.log(release)
            // console.log(typeof release !== "undefined" && release.issuingReleaseFact !== "undefined" && release.issuingReleaseFact !== null)
            if (typeof status !== "undefined" && typeof status.view !== "undefined" && status.view) {
                return "disabled";
            }
            return false;
        }
        $scope.Order = {
            id: null,
            delimDouble: ".",
            status: null
        }

        $scope.sendMessageForAll = false;

        let parsOrder = function (result) {
            $scope.Order = result;
            $scope.Status = searchJsonObj($scope.StatusList, "code", $scope.Order.status)
            if ($scope.Status.wait) {
                waitChangeStatus();
            }
        }

        let getOrder = function (id) {
            console.log("getOrder");
            console.log("запрос данных проектов");
            $location.sendGet(constPatchOrder + "/" + id, null, parsOrder, $scope.load, true)

        }
        let parsStatus = function (response) {
            $scope.StatusList = response;
            getOrder(orderId)
        }
        $location.sendGet(constPatchOrder + "/status", null, parsStatus, null, true);

        $scope.Filt = {}
        $location.parserFilter($scope.Filt);

        let orderId = $scope.Filt.orderId;
        if (orderId === undefined) {
            $location.openPath('/order', {});
        }
        // getOrder(orderId);
        $scope.backOrder = function () {
            $location.path('/order');

        }
        $scope.refresh = function () {
            getOrder(orderId)

        }
        console.log("Start");
        $scope.back = function () {
            $location.openPath('/order')
        }


        let searchJsonObj = function (list, searchField, searchVal) {
            // console.log("searchJson");
            // console.log(list);
            // console.log(searchField);
            // console.log(searchVal);
            // console.log(resultField);
            for (let i = 0; i < list.length; i++) {
                if (list[i][searchField] === searchVal) {
                    return list[i];
                }
            }
        }

        function wait() {
            return new Promise((resolve) => {
                setTimeout(() => {
                    resolve('Timeout resolved');
                }, 5000);
            });
        }

        async function waitChangeStatus() {
            console.log("waitChangeStatus")
            await wait();
            getOrder(orderId);
        }

        $scope.payOrder = function () {
            console.log("pay");
            $location.path('/pay').search({orderId: orderId});
        };
        $scope.loadDoc = false;
        $scope.getOrderDoc = function () {
            console.log("getOrderDoc")

            if ($scope.loadDoc) {
                alert("Ожидайте обрабатывается запрос")
                return;
            }
            $scope.loadDoc = true;
            $http.get(constPatchOrder + "/document"
                , {
                    responseType: 'arraybuffer',
                    params: {
                        orderId: orderId ? orderId : null
                        //Required params
                    },
                }).then(function (response) {

                console.log(response.headers('content-disposition'))

                let downloadLink = document.createElement("a");
                $scope.loadDoc = false;
                document.body.appendChild(downloadLink);
                downloadLink.style.display = "none";
                console.log(response)
                let fName = "response.zip";
                const contentDisposition = response.headers('Content-Disposition');
                if (contentDisposition) {
                    const fileNameRegex = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/;
                    const matches = fileNameRegex.exec(contentDisposition);
                    if (matches != null && matches[1]) {
                        fName = matches[1].replace(/['"]/g, '');
                    }
                }
                let file = new Blob([response.data], {type: 'application/*'});
//Blob, client side object created to with holding browser specific download popup, on the URL created with the help of window obj.

                downloadLink.href = (window.URL || window.webkitURL).createObjectURL(file);
                downloadLink.download = fName;
                downloadLink.click();

                return response;
            }, function errorCallback(response) {
                $scope.loadDoc = false;
                console.log(response)
                if ($location.checkAuthorized(response)) {
                    //     alert(response.data.message);
                }

            });
        }

    }
);