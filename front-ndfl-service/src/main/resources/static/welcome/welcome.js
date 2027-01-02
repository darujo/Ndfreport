angular.module('ndflService').controller('welcomeController', function ($scope, $http, $location) {
    const constPatchOrder = window.location.origin + '/pay-service';
    let parsPay = function (result) {
        console.log("parsPay", result)
        if (result.orderId !== undefined && result.orderId !== null) {
            $location.openPath("/order_status", {"orderId": result.orderId})
        }

    }

    let getPay = function (id) {
        console.log("getPay");
        console.log("запрос данных проектов");
        let load = false;
        $location.sendGet(constPatchOrder + "/" + id, null, parsPay, load, false)

    }
    let filter = {};
    $location.parserFilter(filter)
    console.log("filter.InvId", filter.InvId)
    console.log("filter.SignatureValue", filter.SignatureValue)
    if (filter.InvId !== undefined && filter.SignatureValue !== undefined) {
        getPay(filter.InvId)
    }

});